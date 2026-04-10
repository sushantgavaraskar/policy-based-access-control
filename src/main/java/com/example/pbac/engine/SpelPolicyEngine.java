package com.example.pbac.engine;

import java.util.Map;
import java.util.Objects;

import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

@Component
public class SpelPolicyEngine implements PolicyEngine {

    private final ExpressionParser parser = new SpelExpressionParser();

    @Override
    public boolean evaluate(@NonNull String conditionExpression, @NonNull Map<String, Object> contextVariables) {
        StandardEvaluationContext context = new StandardEvaluationContext();
        context.setRootObject(contextVariables);
        contextVariables.forEach(context::setVariable);
        Expression expression = parser.parseExpression(normalizeExpression(conditionExpression));
        Boolean result = expression.getValue(context, Boolean.class);
        return Boolean.TRUE.equals(result);
    }

    @NonNull
    private String normalizeExpression(@NonNull String rawExpression) {
        String normalized = rawExpression;
        normalized = normalized.replaceAll("(?<![#\\w])user\\.", "#user.");
        normalized = normalized.replaceAll("(?<![#\\w])resource\\.", "#resource.");
        normalized = normalized.replaceAll("(?<![#\\w])action(?![\\w])", "#action");
        normalized = normalized.replaceAll("(?<![#\\w])currentTime(?![\\w])", "#currentTime");
        return Objects.requireNonNull(normalized);
    }
}
