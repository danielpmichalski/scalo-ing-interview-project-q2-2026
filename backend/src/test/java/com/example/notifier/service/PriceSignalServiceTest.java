package com.example.notifier.service;

import com.example.notifier.domain.NotificationTemplate;
import com.example.notifier.domain.PriceSignal;
import com.example.notifier.domain.Recipient;
import com.example.notifier.domain.Rule;
import com.example.notifier.domain.RuleOperator;
import com.example.notifier.mail.MailService;
import com.example.notifier.repository.NotificationTemplateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PriceSignalServiceTest {

  @Mock
  private NotificationTemplateRepository repository;

  @Mock
  private RuleEvaluator ruleEvaluator;

  @Mock
  private MailService mailService;

  @InjectMocks
  private PriceSignalService service;

  private static final PriceSignal GOLD_2000 = new PriceSignal("gold", new BigDecimal("2000.00"));

  // ------------------------------------------------------------------
  // helpers
  // ------------------------------------------------------------------

  private NotificationTemplate templateWithRules(String name, Rule... rules) {
    return NotificationTemplate.builder()
      .id("id-" + name)
      .name(name)
      .subject("subj")
      .body("body")
      .recipients(List.of(Recipient.builder().id("r1").email("a@b.com").build()))
      .rules(List.of(rules))
      .build();
  }

  private Rule anyRule() {
    return Rule.builder()
      .id("rule-1")
      .operator(RuleOperator.ITEM_IS)
      .operand("gold")
      .build();
  }

  // ------------------------------------------------------------------
  // tests
  // ------------------------------------------------------------------

  @Test
  void process_noTemplates_doesNotSendAnyMail() {
    when(repository.findAll()).thenReturn(List.of());

    service.process(GOLD_2000);

    verifyNoInteractions(mailService);
  }

  @Test
  void process_allRulesMatch_sendsMailForTemplate() {
    NotificationTemplate template = templateWithRules("t1", anyRule());
    when(repository.findAll()).thenReturn(List.of(template));
    when(ruleEvaluator.evaluate(any(), any())).thenReturn(true);

    service.process(GOLD_2000);

    verify(mailService).send(template, GOLD_2000);
  }

  @Test
  void process_oneRuleDoesNotMatch_doesNotSendMail() {
    Rule rule1 = anyRule();
    Rule rule2 = Rule.builder().id("rule-2").operator(RuleOperator.PRICE_GTE).operand("3000.00").build();
    NotificationTemplate template = templateWithRules("t1", rule1, rule2);
    when(repository.findAll()).thenReturn(List.of(template));
    // first rule matches, second does not
    when(ruleEvaluator.evaluate(rule1, GOLD_2000)).thenReturn(true);
    when(ruleEvaluator.evaluate(rule2, GOLD_2000)).thenReturn(false);

    service.process(GOLD_2000);

    verifyNoInteractions(mailService);
  }

  @Test
  void process_multipleTemplates_sendsMailOnlyForMatchingOnes() {
    Rule matchingRule    = Rule.builder().id("r-match").operator(RuleOperator.ITEM_IS).operand("gold").build();
    Rule nonMatchingRule = Rule.builder().id("r-nomatch").operator(RuleOperator.PRICE_GTE).operand("9999.00").build();
    NotificationTemplate matching    = templateWithRules("matching",    matchingRule);
    NotificationTemplate notMatching = templateWithRules("notMatching", nonMatchingRule);
    when(repository.findAll()).thenReturn(List.of(matching, notMatching));
    when(ruleEvaluator.evaluate(matchingRule,    GOLD_2000)).thenReturn(true);
    when(ruleEvaluator.evaluate(nonMatchingRule, GOLD_2000)).thenReturn(false);

    service.process(GOLD_2000);

    verify(mailService).send(matching, GOLD_2000);
    verify(mailService, never()).send(eq(notMatching), any());
  }

  @Test
  void process_shortCircuitsOnFirstFailingRule() {
    Rule rule1 = Rule.builder().id("r1").operator(RuleOperator.ITEM_IS).operand("gold").build();
    Rule rule2 = Rule.builder().id("r2").operator(RuleOperator.PRICE_GTE).operand("1000.00").build();
    Rule rule3 = Rule.builder().id("r3").operator(RuleOperator.PRICE_LT).operand("5000.00").build();
    NotificationTemplate template = templateWithRules("t1", rule1, rule2, rule3);
    when(repository.findAll()).thenReturn(List.of(template));
    when(ruleEvaluator.evaluate(rule1, GOLD_2000)).thenReturn(false);

    service.process(GOLD_2000);

    // rule1 fails → stream short-circuits, rule2 and rule3 never evaluated
    verify(ruleEvaluator, never()).evaluate(eq(rule2), any());
    verify(ruleEvaluator, never()).evaluate(eq(rule3), any());
    verifyNoInteractions(mailService);
  }

  @Test
  void process_multipleTemplatesAllMatch_sendsMailForEach() {
    NotificationTemplate t1 = templateWithRules("t1", anyRule());
    NotificationTemplate t2 = templateWithRules("t2", anyRule());
    when(repository.findAll()).thenReturn(List.of(t1, t2));
    when(ruleEvaluator.evaluate(any(), any())).thenReturn(true);

    service.process(GOLD_2000);

    verify(mailService).send(t1, GOLD_2000);
    verify(mailService).send(t2, GOLD_2000);
  }
}