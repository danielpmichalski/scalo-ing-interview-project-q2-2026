package com.example.notifier.service;

import com.azure.cosmos.models.PartitionKey;
import com.example.notifier.domain.NotificationTemplate;
import com.example.notifier.domain.RuleOperator;
import com.example.notifier.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final NotificationTemplateRepository repository;

    public List<NotificationTemplate> findAll() {
        return StreamSupport.stream(repository.findAll().spliterator(), false).toList();
    }

    public NotificationTemplate findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Template not found: " + id));
    }

    public NotificationTemplate create(NotificationTemplate template) {
        template.setId(UUID.randomUUID().toString());
        assignNestedIds(template);
        validateRules(template);
        validateUniqueName(template);
        return repository.save(template);
    }

    public NotificationTemplate update(String id, NotificationTemplate template) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Template not found: " + id);
        }
        template.setId(id);
        assignNestedIds(template);
        validateRules(template);
        validateUniqueName(template);
        return repository.save(template);
    }

    public void delete(String id) {
        repository.deleteById(id, new PartitionKey(id));
    }

    private void validateUniqueName(NotificationTemplate template) {
        List<NotificationTemplate> existing = repository.findByName(template.getName());
        boolean taken = existing.stream()
                .anyMatch(t -> !t.getId().equals(template.getId()));
        if (taken) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Template name already in use: " + template.getName());
        }
    }

    private void validateRules(NotificationTemplate template) {
        long itemCount = template.getRules().stream()
                .filter(r -> r.getOperator() == RuleOperator.ITEM_IS || r.getOperator() == RuleOperator.ITEM_IS_NOT)
                .count();
        if (itemCount != 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Template must have exactly one item type rule (ITEM_IS or ITEM_IS_NOT), found: " + itemCount);
        }
        long priceCount = template.getRules().stream()
                .filter(r -> r.getOperator() != RuleOperator.ITEM_IS && r.getOperator() != RuleOperator.ITEM_IS_NOT)
                .count();
        if (priceCount < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Template must have at least one price rule, found: " + priceCount);
        }
    }

    private void assignNestedIds(NotificationTemplate template) {
        if (template.getRecipients() != null) {
            template.getRecipients().stream()
                    .filter(r -> r.getId() == null || r.getId().isBlank())
                    .forEach(r -> r.setId(UUID.randomUUID().toString()));
        }
        if (template.getRules() != null) {
            template.getRules().stream()
                    .filter(r -> r.getId() == null || r.getId().isBlank())
                    .forEach(r -> r.setId(UUID.randomUUID().toString()));
        }
    }
}
