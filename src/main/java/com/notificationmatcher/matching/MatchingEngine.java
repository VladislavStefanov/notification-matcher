package com.notificationmatcher.matching;

import com.notificationmatcher.matching.model.GroupOperator;
import com.notificationmatcher.matching.model.RuleGroup;
import com.notificationmatcher.notification.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.BailErrorStrategy;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.misc.ParseCancellationException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class MatchingEngine {

    private final RuleEvaluator ruleEvaluator;

    public boolean matches(Notification notification, Map<String, Object> customerAttributes) {
        if (notification.getTargetingRules() == null || notification.getTargetingRules().isBlank()) {
            return true;
        }

        try {
            RuleGroup ruleGroup = parse(notification.getTargetingRules());
            return evaluateGroup(ruleGroup, customerAttributes);
        } catch (ParseCancellationException e) {
            log.warn("Syntax error in targeting rules for notification {}: {}", notification.getId(), e.getMessage());
            return false;
        } catch (Exception e) {
            log.warn("Failed to evaluate targeting rules for notification {}: {}", notification.getId(), e.getMessage());
            return false;
        }
    }

    public List<Notification> filterMatching(List<Notification> notifications, Map<String, Object> customerAttributes) {
        return notifications.stream()
                .filter(n -> matches(n, customerAttributes))
                .toList();
    }

    private RuleGroup parse(String rules) {
        NotificationFilterLexer lexer = new NotificationFilterLexer(CharStreams.fromString(rules));
        lexer.removeErrorListeners();
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        NotificationFilterParser parser = new NotificationFilterParser(tokens);
        parser.removeErrorListeners();
        parser.setErrorHandler(new BailErrorStrategy());
        NotificationFilterParser.FilterContext tree = parser.filter();
        return new FilterRuleVisitor().parseFilter(tree);
    }

    private boolean evaluateGroup(RuleGroup group, Map<String, Object> customerAttributes) {
        boolean andMode = group.getOperator() == GroupOperator.AND;

        for (var condition : group.getConditions()) {
            boolean result = ruleEvaluator.evaluate(condition, customerAttributes);
            if (andMode && !result) return false;
            if (!andMode && result) return true;
        }

        for (var subGroup : group.getGroups()) {
            boolean result = evaluateGroup(subGroup, customerAttributes);
            if (andMode && !result) return false;
            if (!andMode && result) return true;
        }

        return andMode;
    }
}
