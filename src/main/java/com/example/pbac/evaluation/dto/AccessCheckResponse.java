package com.example.pbac.evaluation.dto;

import com.example.pbac.domain.model.AccessDecision;

public class AccessCheckResponse {

    private AccessDecision decision;

    public AccessCheckResponse() {
    }

    public AccessCheckResponse(AccessDecision decision) {
        this.decision = decision;
    }

    public AccessDecision getDecision() {
        return decision;
    }

    public void setDecision(AccessDecision decision) {
        this.decision = decision;
    }
}
