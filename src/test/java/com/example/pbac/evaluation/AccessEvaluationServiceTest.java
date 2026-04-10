package com.example.pbac.evaluation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.pbac.domain.model.AccessDecision;
import com.example.pbac.domain.model.AppUser;
import com.example.pbac.domain.model.Policy;
import com.example.pbac.domain.model.PolicyEffect;
import com.example.pbac.domain.model.ProtectedResource;
import com.example.pbac.domain.repository.AppUserRepository;
import com.example.pbac.domain.repository.ProtectedResourceRepository;
import com.example.pbac.engine.PolicyEngine;
import com.example.pbac.engine.SpelPolicyEngine;
import com.example.pbac.policy.PolicyService;

@ExtendWith(MockitoExtension.class)
class AccessEvaluationServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private ProtectedResourceRepository protectedResourceRepository;

    @Mock
    private PolicyService policyService;

    @Test
    void denyPolicyOverridesAllowPolicy() {
        PolicyEngine policyEngine = new SpelPolicyEngine();
        AccessEvaluationService accessEvaluationService = new AccessEvaluationService(
            appUserRepository,
            protectedResourceRepository,
            policyService,
            policyEngine);

        Long userId = 1L;
        Long resourceId = 10L;

        AppUser user = new AppUser();
        user.setId(userId);
        user.setDepartment("SALES");

        ProtectedResource resource = new ProtectedResource();
        resource.setId(resourceId);
        resource.setDepartment("SALES");

        Policy allowPolicy = new Policy();
        allowPolicy.setEffect(PolicyEffect.ALLOW);
        allowPolicy.setConditionExpression("#action == 'READ'");

        Policy denyPolicy = new Policy();
        denyPolicy.setEffect(PolicyEffect.DENY);
        denyPolicy.setConditionExpression("#action == 'READ'");

        when(appUserRepository.findById(userId)).thenReturn(Optional.of(user));
        when(protectedResourceRepository.findById(resourceId)).thenReturn(Optional.of(resource));
        when(policyService.listActivePolicies()).thenReturn(List.of(allowPolicy, denyPolicy));

        AccessDecision decision = accessEvaluationService.evaluateAccess(userId, resourceId, "READ");

        assertEquals(AccessDecision.DENY, decision);
    }

    @Test
    void returnsDenyWhenUserOrResourceNotFound() {
        PolicyEngine policyEngine = new SpelPolicyEngine();
        AccessEvaluationService accessEvaluationService = new AccessEvaluationService(
            appUserRepository,
            protectedResourceRepository,
            policyService,
            policyEngine);

        when(appUserRepository.findById(1L)).thenReturn(Optional.empty());

        AccessDecision decision = accessEvaluationService.evaluateAccess(1L, 10L, "READ");

        assertEquals(AccessDecision.DENY, decision);
    }
}
