package com.example.notifier.repository;

import com.azure.spring.data.cosmos.repository.CosmosRepository;
import com.example.notifier.domain.NotificationTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationTemplateRepository extends CosmosRepository<NotificationTemplate, String> {
    List<NotificationTemplate> findByActiveTrue();
    List<NotificationTemplate> findByName(String name);
}
