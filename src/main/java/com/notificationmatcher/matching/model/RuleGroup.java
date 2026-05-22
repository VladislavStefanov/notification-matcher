package com.notificationmatcher.matching.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class RuleGroup {

    private GroupOperator operator = GroupOperator.AND;
    private List<Condition> conditions = new ArrayList<>();
    private List<RuleGroup> groups = new ArrayList<>();
}
