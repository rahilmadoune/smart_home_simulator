package com.smarthome.automation;

import com.smarthome.models.Blueprint;

public interface Condition extends java.io.Serializable {
    boolean evaluate(Blueprint blueprint);
}
