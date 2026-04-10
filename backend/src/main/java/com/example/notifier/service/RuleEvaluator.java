package com.example.notifier.service;

import com.example.notifier.domain.PriceSignal;
import com.example.notifier.domain.Rule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class RuleEvaluator {

    public boolean evaluate(Rule rule, PriceSignal signal) {
        return switch (rule.getOperator()) {
            case ITEM_IS      -> rule.getOperand().equalsIgnoreCase(signal.itemType());
            case ITEM_IS_NOT  -> !rule.getOperand().equalsIgnoreCase(signal.itemType());
            case PRICE_EQUAL  -> signal.price().compareTo(operand(rule)) == 0;
            case PRICE_GTE    -> signal.price().compareTo(operand(rule)) >= 0;
            case PRICE_GT     -> signal.price().compareTo(operand(rule)) > 0;
            case PRICE_LTE    -> signal.price().compareTo(operand(rule)) <= 0;
            case PRICE_LT     -> signal.price().compareTo(operand(rule)) < 0;
        };
    }

    private BigDecimal operand(Rule rule) {
        return new BigDecimal(rule.getOperand());
    }
}
