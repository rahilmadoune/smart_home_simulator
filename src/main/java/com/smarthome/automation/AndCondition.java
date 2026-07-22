package com.smarthome.automation;

import com.smarthome.models.Blueprint;

public class AndCondition implements Condition {
    private final Condition condition1;
    private final Condition condition2;

    public AndCondition(Condition condition1, Condition condition2) {
        this.condition1 = condition1;
        this.condition2 = condition2;
    }

    public Condition getCondition1() { return condition1; }
    public Condition getCondition2() { return condition2; }

    @Override
    public boolean evaluate(Blueprint blueprint) {
        return condition1.evaluate(blueprint) && condition2.evaluate(blueprint);
    }
}
