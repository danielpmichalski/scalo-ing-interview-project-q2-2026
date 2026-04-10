package com.example.notifier.service;

import com.azure.cosmos.models.PartitionKey;
import com.example.notifier.domain.NotificationTemplate;
import com.example.notifier.domain.Recipient;
import com.example.notifier.domain.Rule;
import com.example.notifier.domain.RuleOperator;
import com.example.notifier.repository.NotificationTemplateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@ExtendWith(MockitoExtension.class)
class TemplateServiceTest {

  @Mock
  private NotificationTemplateRepository repository;

  @InjectMocks
  private TemplateService service;

  // ------------------------------------------------------------------
  // helpers
  // ------------------------------------------------------------------

  /**
   * A valid template with no id set (mirrors what the mapper produces from a request).
   */
  private NotificationTemplate newTemplate(String name) {
    return NotificationTemplate.builder()
      .name(name)
      .subject("Subject")
      .body("Body")
      .recipients(List.of(Recipient.builder().id("r1").email("a@b.com").build()))
      .rules(List.of(
        Rule.builder().id("rule-1").operator(RuleOperator.ITEM_IS).operand("gold").build(),
        Rule.builder().id("rule-2").operator(RuleOperator.PRICE_GTE).operand("1000.00").build()
      ))
      .build();
  }

  private NotificationTemplate savedTemplate(String id, String name) {
    NotificationTemplate t = newTemplate(name);
    t.setId(id);
    return t;
  }

  // ------------------------------------------------------------------
  // findAll
  // ------------------------------------------------------------------

  @Test
  void findAll_returnsMappedList() {
    NotificationTemplate t1 = savedTemplate("id-1", "Alpha");
    NotificationTemplate t2 = savedTemplate("id-2", "Beta");
    when(repository.findAll()).thenReturn(List.of(t1, t2));

    List<NotificationTemplate> result = service.findAll();

    assertThat(result).containsExactly(t1, t2);
  }

  // ------------------------------------------------------------------
  // findById
  // ------------------------------------------------------------------

  @Test
  void findById_returnsTemplateWhenFound() {
    NotificationTemplate template = savedTemplate("id-1", "Alpha");
    when(repository.findById("id-1")).thenReturn(Optional.of(template));

    assertThat(service.findById("id-1")).isEqualTo(template);
  }

  @Test
  void findById_throws404WhenNotFound() {
    when(repository.findById("missing")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.findById("missing"))
      .isInstanceOfSatisfying(ResponseStatusException.class,
        ex -> assertThat(ex.getStatusCode()).isEqualTo(NOT_FOUND));
  }

  // ------------------------------------------------------------------
  // create — happy path
  // ------------------------------------------------------------------

  @Test
  void create_assignsNewId() {
    NotificationTemplate template = newTemplate("Alpha");
    when(repository.findByName("Alpha")).thenReturn(List.of());
    when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    NotificationTemplate result = service.create(template);

    assertThat(result.getId()).isNotNull().isNotBlank();
  }

  @Test
  void create_returnsPersistedTemplate() {
    NotificationTemplate template = newTemplate("Alpha");
    NotificationTemplate persisted = savedTemplate("generated-id", "Alpha");
    when(repository.findByName("Alpha")).thenReturn(List.of());
    when(repository.save(any())).thenReturn(persisted);

    assertThat(service.create(template)).isEqualTo(persisted);
  }

  @Test
  void create_assignsIdsToNestedEntitiesWithoutIds() {
    NotificationTemplate template = NotificationTemplate.builder()
      .name("Alpha").subject("s").body("b")
      .recipients(List.of(Recipient.builder().email("a@b.com").build()))   // no id
      .rules(List.of(
        Rule.builder().operator(RuleOperator.ITEM_IS).operand("gold").build(),    // no id
        Rule.builder().operator(RuleOperator.PRICE_GTE).operand("1000").build()   // no id
      ))
      .build();
    when(repository.findByName(any())).thenReturn(List.of());
    when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    NotificationTemplate result = service.create(template);

    assertThat(result.getRecipients()).allMatch(r -> r.getId() != null && !r.getId().isBlank());
    assertThat(result.getRules()).allMatch(r -> r.getId() != null && !r.getId().isBlank());
  }

  @Test
  void create_preservesExistingNestedIds() {
    String recipientId = "existing-recipient";
    String ruleId = "existing-rule";
    NotificationTemplate template = NotificationTemplate.builder()
      .name("Alpha").subject("s").body("b")
      .recipients(List.of(Recipient.builder().id(recipientId).email("a@b.com").build()))
      .rules(List.of(
        Rule.builder().id(ruleId).operator(RuleOperator.ITEM_IS).operand("gold").build(),
        Rule.builder().operator(RuleOperator.PRICE_GTE).operand("1000").build()   // no id → gets one
      ))
      .build();
    when(repository.findByName(any())).thenReturn(List.of());
    when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    NotificationTemplate result = service.create(template);

    assertThat(result.getRecipients().get(0).getId()).isEqualTo(recipientId);
    assertThat(result.getRules().get(0).getId()).isEqualTo(ruleId);
    assertThat(result.getRules().get(1).getId()).isNotNull().isNotBlank();
  }

  // ------------------------------------------------------------------
  // create — name uniqueness validation
  // ------------------------------------------------------------------

  @Test
  void create_throws400WhenNameAlreadyTaken() {
    NotificationTemplate template = newTemplate("Alpha");
    NotificationTemplate existing = savedTemplate("other-id", "Alpha");
    when(repository.findByName("Alpha")).thenReturn(List.of(existing));

    assertThatThrownBy(() -> service.create(template))
      .isInstanceOfSatisfying(ResponseStatusException.class,
        ex -> assertThat(ex.getStatusCode()).isEqualTo(BAD_REQUEST));
  }

  // ------------------------------------------------------------------
  // create — rule validation
  // ------------------------------------------------------------------

  @Test
  void create_throws400WhenNoItemTypeRule() {
    NotificationTemplate template = NotificationTemplate.builder()
      .name("Alpha").subject("s").body("b")
      .recipients(List.of(Recipient.builder().id("r1").email("a@b.com").build()))
      .rules(List.of(
        Rule.builder().id("r1").operator(RuleOperator.PRICE_GTE).operand("1000").build(),
        Rule.builder().id("r2").operator(RuleOperator.PRICE_LT).operand("5000").build()
      ))
      .build();

    assertThatThrownBy(() -> service.create(template))
      .isInstanceOfSatisfying(ResponseStatusException.class,
        ex -> assertThat(ex.getStatusCode()).isEqualTo(BAD_REQUEST));
  }

  @Test
  void create_throws400WhenMultipleItemTypeRules() {
    NotificationTemplate template = NotificationTemplate.builder()
      .name("Alpha").subject("s").body("b")
      .recipients(List.of(Recipient.builder().id("r1").email("a@b.com").build()))
      .rules(List.of(
        Rule.builder().id("r1").operator(RuleOperator.ITEM_IS).operand("gold").build(),
        Rule.builder().id("r2").operator(RuleOperator.ITEM_IS_NOT).operand("silver").build(),
        Rule.builder().id("r3").operator(RuleOperator.PRICE_GTE).operand("1000").build()
      ))
      .build();

    assertThatThrownBy(() -> service.create(template))
      .isInstanceOfSatisfying(ResponseStatusException.class,
        ex -> assertThat(ex.getStatusCode()).isEqualTo(BAD_REQUEST));
  }

  @Test
  void create_throws400WhenNoPriceRule() {
    NotificationTemplate template = NotificationTemplate.builder()
      .name("Alpha").subject("s").body("b")
      .recipients(List.of(Recipient.builder().id("r1").email("a@b.com").build()))
      .rules(List.of(
        Rule.builder().id("r1").operator(RuleOperator.ITEM_IS).operand("gold").build()
      ))
      .build();

    assertThatThrownBy(() -> service.create(template))
      .isInstanceOfSatisfying(ResponseStatusException.class,
        ex -> assertThat(ex.getStatusCode()).isEqualTo(BAD_REQUEST));
  }

  @Test
  void create_acceptsItemIsNotAsItemTypeRule() {
    NotificationTemplate template = NotificationTemplate.builder()
      .name("Alpha").subject("s").body("b")
      .recipients(List.of(Recipient.builder().id("r1").email("a@b.com").build()))
      .rules(List.of(
        Rule.builder().id("r1").operator(RuleOperator.ITEM_IS_NOT).operand("silver").build(),
        Rule.builder().id("r2").operator(RuleOperator.PRICE_GTE).operand("1000").build()
      ))
      .build();
    when(repository.findByName(any())).thenReturn(List.of());
    when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    assertThat(service.create(template)).isNotNull();
  }

  // ------------------------------------------------------------------
  // update — happy path
  // ------------------------------------------------------------------

  @Test
  void update_setsIdFromPathParam() {
    NotificationTemplate template = newTemplate("Alpha");
    when(repository.existsById("id-1")).thenReturn(true);
    when(repository.findByName("Alpha")).thenReturn(List.of());
    when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    NotificationTemplate result = service.update("id-1", template);

    assertThat(result.getId()).isEqualTo("id-1");
  }

  @Test
  void update_returnsPersistedTemplate() {
    NotificationTemplate template = newTemplate("Alpha");
    NotificationTemplate persisted = savedTemplate("id-1", "Alpha");
    when(repository.existsById("id-1")).thenReturn(true);
    when(repository.findByName("Alpha")).thenReturn(List.of());
    when(repository.save(any())).thenReturn(persisted);

    assertThat(service.update("id-1", template)).isEqualTo(persisted);
  }

  // ------------------------------------------------------------------
  // update — not found
  // ------------------------------------------------------------------

  @Test
  void update_throws404WhenNotFound() {
    when(repository.existsById("missing")).thenReturn(false);

    assertThatThrownBy(() -> service.update("missing", newTemplate("Alpha")))
      .isInstanceOfSatisfying(ResponseStatusException.class,
        ex -> assertThat(ex.getStatusCode()).isEqualTo(NOT_FOUND));
  }

  // ------------------------------------------------------------------
  // update — name uniqueness
  // ------------------------------------------------------------------

  @Test
  void update_throws400WhenNameTakenByOtherTemplate() {
    NotificationTemplate template = newTemplate("Alpha");
    NotificationTemplate other = savedTemplate("other-id", "Alpha");
    when(repository.existsById("id-1")).thenReturn(true);
    when(repository.findByName("Alpha")).thenReturn(List.of(other));

    assertThatThrownBy(() -> service.update("id-1", template))
      .isInstanceOfSatisfying(ResponseStatusException.class,
        ex -> assertThat(ex.getStatusCode()).isEqualTo(BAD_REQUEST));
  }

  @Test
  void update_allowsSameNameAsItself() {
    NotificationTemplate template = newTemplate("Alpha");
    // findByName returns the template being updated — same id → not a conflict
    NotificationTemplate self = savedTemplate("id-1", "Alpha");
    when(repository.existsById("id-1")).thenReturn(true);
    when(repository.findByName("Alpha")).thenReturn(List.of(self));
    when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    assertThat(service.update("id-1", template).getId()).isEqualTo("id-1");
  }

  // ------------------------------------------------------------------
  // delete
  // ------------------------------------------------------------------

  @Test
  void delete_callsRepositoryWithCorrectIdAndPartitionKey() {
    service.delete("id-1");

    verify(repository).deleteById(eq("id-1"), any(PartitionKey.class));
  }
}
