package com.example.pbac.engine;

import java.util.Map;

import org.springframework.lang.NonNull;

public interface PolicyEngine {

    boolean evaluate(@NonNull String conditionExpression, @NonNull Map<String, Object> contextVariables);
}
