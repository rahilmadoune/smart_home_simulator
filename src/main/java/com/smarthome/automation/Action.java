package com.smarthome.automation;

import com.smarthome.models.Blueprint;

public interface Action extends java.io.Serializable {
    void execute(Blueprint blueprint, boolean conditionMatched);
}
