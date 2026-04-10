package com.example.notifier.api.dto;

import java.util.List;

public record TemplateResponse(
        String id,
        String name,
        String subject,
        String body,
        List<RecipientDto> recipients,
        List<RuleDto> rules
) {}
