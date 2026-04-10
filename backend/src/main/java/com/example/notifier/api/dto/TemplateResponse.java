package com.example.notifier.api.dto;

import java.util.List;

public record TemplateResponse(
        String id,
        String name,
        String subject,
        String body,
        boolean active,
        List<RecipientDto> recipients,
        List<RuleDto> rules
) {}
