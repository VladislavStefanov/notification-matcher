package com.notificationmatcher.matching;

import com.notificationmatcher.matching.model.Condition;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Component
public class RuleEvaluator {

    public boolean evaluate(Condition condition, Map<String, Object> customerAttributes) {
        Object customerValue = customerAttributes.get(condition.getField());
        if (customerValue == null) {
            return false;
        }

        Object ruleValue = condition.getValue();

        return switch (condition.getOp()) {
            case EQUALS -> equalsMatch(customerValue, ruleValue);
            case NOT_EQUALS -> !equalsMatch(customerValue, ruleValue);
            case GREATER_THAN -> compareNumbers(customerValue, ruleValue) > 0;
            case GREATER_THAN_OR_EQUAL -> compareNumbers(customerValue, ruleValue) >= 0;
            case LESS_THAN -> compareNumbers(customerValue, ruleValue) < 0;
            case LESS_THAN_OR_EQUAL -> compareNumbers(customerValue, ruleValue) <= 0;
            case CONTAINS -> containsMatch(customerValue, ruleValue);
            case IN -> inMatch(customerValue, ruleValue);
        };
    }

    private boolean equalsMatch(Object customerValue, Object ruleValue) {
        return customerValue.toString().equalsIgnoreCase(ruleValue.toString());
    }

    private int compareNumbers(Object customerValue, Object ruleValue) {
        double customer = toDouble(customerValue);
        double rule = toDouble(ruleValue);
        return Double.compare(customer, rule);
    }

    private boolean containsMatch(Object customerValue, Object ruleValue) {
        if (customerValue instanceof Collection<?> col) {
            return col.stream().anyMatch(item -> item.toString().equalsIgnoreCase(ruleValue.toString()));
        }
        return customerValue.toString().toLowerCase().contains(ruleValue.toString().toLowerCase());
    }

    private boolean inMatch(Object customerValue, Object ruleValue) {
        if (ruleValue instanceof List<?> list) {
            return list.stream().anyMatch(item -> item.toString().equalsIgnoreCase(customerValue.toString()));
        }
        return equalsMatch(customerValue, ruleValue);
    }

    private double toDouble(Object value) {
        if (value instanceof Number n) {
            return n.doubleValue();
        }
        return Double.parseDouble(value.toString());
    }
}
