package com.example.notifier.service;

import com.example.notifier.domain.PriceSignal;
import com.example.notifier.mail.MailService;
import com.example.notifier.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PriceSignalService {

    private final NotificationTemplateRepository repository;
    private final RuleEvaluator ruleEvaluator;
    private final MailService mailService;

    public void process(PriceSignal signal) {
        log.info("Processing price signal: itemType={}, price={}", signal.itemType(), signal.price());

        repository.findByActiveTrue().forEach(template -> {
            boolean allRulesMatch = template.getRules().stream()
                    .allMatch(rule -> ruleEvaluator.evaluate(rule, signal));

            if (allRulesMatch) {
                log.info("Template '{}' matched — sending notifications", template.getName());
                mailService.send(template, signal);
            }
        });
    }
}
