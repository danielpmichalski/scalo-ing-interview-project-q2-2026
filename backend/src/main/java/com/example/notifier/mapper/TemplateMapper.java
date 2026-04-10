package com.example.notifier.mapper;

import com.example.notifier.api.dto.RecipientDto;
import com.example.notifier.api.dto.RuleDto;
import com.example.notifier.api.dto.TemplateRequest;
import com.example.notifier.api.dto.TemplateResponse;
import com.example.notifier.domain.NotificationTemplate;
import com.example.notifier.domain.Recipient;
import com.example.notifier.domain.Rule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TemplateMapper {

    TemplateResponse toResponse(NotificationTemplate template);

    List<TemplateResponse> toResponseList(List<NotificationTemplate> templates);

    @Mapping(target = "id", ignore = true)
    NotificationTemplate toEntity(TemplateRequest request);

    RecipientDto toRecipientDto(Recipient recipient);

    Recipient toRecipient(RecipientDto dto);

    RuleDto toRuleDto(Rule rule);

    Rule toRule(RuleDto dto);
}
