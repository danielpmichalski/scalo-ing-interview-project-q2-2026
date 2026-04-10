package com.example.notifier.service;

import com.azure.cosmos.models.PartitionKey;
import com.example.notifier.domain.NotificationTemplate;
import com.example.notifier.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final NotificationTemplateRepository repository;

    public List<NotificationTemplate> findAll() {
        List<NotificationTemplate> result = new ArrayList<>();
        repository.findAll().forEach(result::add);
        return result;
    }

    public NotificationTemplate findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Template not found: " + id));
    }

    public NotificationTemplate create(NotificationTemplate template) {
        template.setId(UUID.randomUUID().toString());
        assignNestedIds(template);
        return repository.save(template);
    }

    public NotificationTemplate update(String id, NotificationTemplate template) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Template not found: " + id);
        }
        template.setId(id);
        assignNestedIds(template);
        return repository.save(template);
    }

    public void delete(String id) {
        repository.deleteById(id, new PartitionKey(id));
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
