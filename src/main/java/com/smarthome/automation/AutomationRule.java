package com.smarthome.automation;

import com.smarthome.models.Blueprint;

public class AutomationRule implements java.io.Serializable {
    private final String name;
    private final Condition condition;
    private final Action action;
    private boolean lastConditionState = false;
    private boolean active = true;

    public AutomationRule(String name, Condition condition, Action action) {
        this.name = name;
        this.condition = condition;
        this.action = action;
    }

    public void evaluateAndExecute(Blueprint blueprint) {
        if (!active) return;
        
        boolean currentConditionState = condition.evaluate(blueprint);
        
        // State reconciliation: apply action logically bound to condition state
        if (currentConditionState != lastConditionState) {
            System.out.println("[AUTOMATION] Rule State Changed: " + name + " -> " + currentConditionState);
            action.execute(blueprint, currentConditionState);
        }
        
        lastConditionState = currentConditionState;
    }

    public String getName() { return name; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Condition getCondition() { return condition; }
    public Action getAction() { return action; }
}
