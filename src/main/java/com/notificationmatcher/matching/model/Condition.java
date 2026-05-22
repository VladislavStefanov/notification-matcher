package com.notificationmatcher.matching.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Condition {

    private String field;
    private ConditionOperator op;

    /**
     * For most operators: a single String or Number value.
     * For IN: a List of String/Number values parsed from the DSL value list.
     */
    private Object value;
}
