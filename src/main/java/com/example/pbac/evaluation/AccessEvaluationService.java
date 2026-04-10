package com.example.pbac.evaluation;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.lang.NonNull;

import com.example.pbac.domain.model.AccessDecision;
import com.example.pbac.domain.model.AppUser;
import com.example.pbac.domain.model.Policy;
import com.example.pbac.domain.model.PolicyEffect;
import com.example.pbac.domain.model.ProtectedResource;
import com.example.pbac.domain.repository.AppUserRepository;
import com.example.pbac.domain.repository.ProtectedResourceRepository;
import com.example.pbac.engine.PolicyEngine;
import com.example.pbac.policy.PolicyService;

@Service
public class AccessEvaluationService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final AppUserRepository appUserRepository;
    private final ProtectedResourceRepository protectedResourceRepository;
    private final PolicyService policyService;
    private final PolicyEngine policyEngine;

    public AccessEvaluationService(AppUserRepository appUserRepository,
                                   ProtectedResourceRepository protectedResourceRepository,
                                   PolicyService policyService,
                                   PolicyEngine policyEngine) {
        this.appUserRepository = appUserRepository;
        this.protectedResourceRepository = protectedResourceRepository;
        this.policyService = policyService;
        this.policyEngine = policyEngine;
    }

    public AccessDecision evaluateAccess(@NonNull Long userId, @NonNull Long resourceId, @NonNull String action) {
        AppUser user = appUserRepository.findById(userId).orElse(null);
        ProtectedResource resource = protectedResourceRepository.findById(resourceId).orElse(null);

        if (user == null || resource == null) {
            return AccessDecision.DENY;
        }

        Map<String, Object> context = new HashMap<>();
        context.put("user", user);
        context.put("resource", resource);
        context.put("action", action);
        context.put("currentTime", LocalTime.now().format(TIME_FORMATTER));

        List<Policy> activePolicies = policyService.listActivePolicies();
        boolean allowMatched = false;

        for (Policy policy : activePolicies) {
            boolean conditionMatches;
            try {
                conditionMatches = policyEngine.evaluate(
                    Objects.requireNonNull(policy.getConditionExpression()),
                    context);
            } catch (RuntimeException ex) {
                conditionMatches = false;
            }

            if (!conditionMatches) {
                continue;
            }
            if (policy.getEffect() == PolicyEffect.DENY) {
                return AccessDecision.DENY;
            }
            if (policy.getEffect() == PolicyEffect.ALLOW) {
                allowMatched = true;
            }
        }

        return allowMatched ? AccessDecision.ALLOW : AccessDecision.DENY;
    }
}
