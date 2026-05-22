package com.notificationmatcher.matching;

import com.notificationmatcher.matching.model.Condition;
import com.notificationmatcher.matching.model.ConditionOperator;
import com.notificationmatcher.matching.model.GroupOperator;
import com.notificationmatcher.matching.model.RuleGroup;

import java.util.List;

public class FilterRuleVisitor extends NotificationFilterBaseVisitor<Object> {

    /**
     * Entry point — returns the top-level RuleGroup.
     */
    public RuleGroup parseFilter(NotificationFilterParser.FilterContext ctx) {
        return toRuleGroup(visitOr_expr(ctx.or_expr()));
    }

    @Override
    public Object visitOr_expr(NotificationFilterParser.Or_exprContext ctx) {
        List<NotificationFilterParser.And_exprContext> parts = ctx.and_expr();
        if (parts.size() == 1) {
            return visitAnd_expr(parts.get(0));
        }
        RuleGroup group = new RuleGroup();
        group.setOperator(GroupOperator.OR);
        for (var part : parts) {
            group.getGroups().add(toRuleGroup(visitAnd_expr(part)));
        }
        return group;
    }

    @Override
    public Object visitAnd_expr(NotificationFilterParser.And_exprContext ctx) {
        List<NotificationFilterParser.PrimaryContext> parts = ctx.primary();
        if (parts.size() == 1) {
            return visit(parts.get(0));
        }
        RuleGroup group = new RuleGroup();
        group.setOperator(GroupOperator.AND);
        for (var part : parts) {
            Object result = visit(part);
            if (result instanceof Condition c) {
                group.getConditions().add(c);
            } else if (result instanceof RuleGroup g) {
                group.getGroups().add(g);
            }
        }
        return group;
    }

    @Override
    public Object visitParenExpr(NotificationFilterParser.ParenExprContext ctx) {
        return visitOr_expr(ctx.or_expr());
    }

    @Override
    public Object visitConditionExpr(NotificationFilterParser.ConditionExprContext ctx) {
        return visit(ctx.condition());
    }

    @Override
    public Object visitComparisonCondition(NotificationFilterParser.ComparisonConditionContext ctx) {
        String field = ctx.IDENTIFIER().getText();
        ConditionOperator op = resolveOp(ctx.op());
        Object value = visit(ctx.value());

        Condition condition = new Condition();
        condition.setField(field);
        condition.setOp(op);
        condition.setValue(value);
        return condition;
    }

    @Override
    public Object visitInCondition(NotificationFilterParser.InConditionContext ctx) {
        String field = ctx.IDENTIFIER().getText();
        List<Object> values = ctx.value_list().value().stream()
                .map(this::visit)
                .toList();

        Condition condition = new Condition();
        condition.setField(field);
        condition.setOp(ConditionOperator.IN);
        condition.setValue(values);
        return condition;
    }

    @Override
    public Object visitStringValue(NotificationFilterParser.StringValueContext ctx) {
        String raw = ctx.STRING().getText();
        // Strip surrounding single quotes and unescape doubled single quotes
        return raw.substring(1, raw.length() - 1).replace("''", "'");
    }

    @Override
    public Object visitNumberValue(NotificationFilterParser.NumberValueContext ctx) {
        String text = ctx.NUMBER().getText();
        if (text.contains(".")) {
            return Double.parseDouble(text);
        }
        return Long.parseLong(text);
    }

    private ConditionOperator resolveOp(NotificationFilterParser.OpContext ctx) {
        String text = ctx.getText();
        return switch (text) {
            case "=" -> ConditionOperator.EQUALS;
            case "!=", "<>" -> ConditionOperator.NOT_EQUALS;
            case ">" -> ConditionOperator.GREATER_THAN;
            case ">=" -> ConditionOperator.GREATER_THAN_OR_EQUAL;
            case "<" -> ConditionOperator.LESS_THAN;
            case "<=" -> ConditionOperator.LESS_THAN_OR_EQUAL;
            case "CONTAINS", "contains", "Contains" -> ConditionOperator.CONTAINS;
            default -> throw new IllegalArgumentException("Unknown operator: " + text);
        };
    }

    private RuleGroup toRuleGroup(Object result) {
        if (result instanceof RuleGroup rg) {
            return rg;
        }
        if (result instanceof Condition c) {
            RuleGroup group = new RuleGroup();
            group.setOperator(GroupOperator.AND);
            group.getConditions().add(c);
            return group;
        }
        throw new IllegalStateException("Unexpected parse result: " + result);
    }
}
