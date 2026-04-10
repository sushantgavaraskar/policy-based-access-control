package com.example.pbac.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.example.pbac.domain.model.AppUser;
import com.example.pbac.domain.model.ProtectedResource;
import com.example.pbac.domain.model.Role;

class SpelPolicyEngineTest {

    @Test
    void evaluatesRoleBasedRule() {
        SpelPolicyEngine policyEngine = new SpelPolicyEngine();
        AppUser user = new AppUser();
        Role role = new Role();
        role.setName("ADMIN");
        user.setRole(role);

        Map<String, Object> context = new HashMap<>();
        context.put("user", user);

        boolean result = policyEngine.evaluate("#user.role.name == 'ADMIN'", context);

        assertTrue(result);
    }

    @Test
    void evaluatesContextualDepartmentAndTimeRule() {
        SpelPolicyEngine policyEngine = new SpelPolicyEngine();
        AppUser user = new AppUser();
        user.setDepartment("SALES");

        ProtectedResource resource = new ProtectedResource();
        resource.setDepartment("SALES");

        Map<String, Object> context = new HashMap<>();
        context.put("user", user);
        context.put("resource", resource);
        context.put("currentTime", "17:30");

        boolean result = policyEngine.evaluate(
                "#user.department == #resource.department and #currentTime < '18:00'",
                context);

        assertTrue(result);
    }

    @Test
    void evaluatesToFalseWhenConditionDoesNotMatch() {
        SpelPolicyEngine policyEngine = new SpelPolicyEngine();
        AppUser user = new AppUser();
        user.setDepartment("IT");

        ProtectedResource resource = new ProtectedResource();
        resource.setDepartment("FINANCE");

        Map<String, Object> context = new HashMap<>();
        context.put("user", user);
        context.put("resource", resource);

        boolean result = policyEngine.evaluate("#user.department == #resource.department", context);

        assertFalse(result);
    }
}
