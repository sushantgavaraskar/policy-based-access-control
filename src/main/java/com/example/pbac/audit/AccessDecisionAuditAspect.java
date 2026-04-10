package com.example.pbac.audit;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import com.example.pbac.domain.model.AccessDecision;

@Aspect
@Component
public class AccessDecisionAuditAspect {

    private final AuditService auditService;

    public AccessDecisionAuditAspect(AuditService auditService) {
        this.auditService = auditService;
    }

    @Around("execution(* com.example.pbac.evaluation.AccessEvaluationService.evaluateAccess(..)) && args(userId, resourceId, action)")
    public Object auditDecision(ProceedingJoinPoint joinPoint,
                                Long userId,
                                Long resourceId,
                                String action) throws Throwable {
        try {
            Object result = joinPoint.proceed();
            AccessDecision decision = (result instanceof AccessDecision accessDecision)
                    ? accessDecision
                    : AccessDecision.DENY;
            auditService.logDecision(userId, resourceId, action, decision);
            return result;
        } catch (Throwable ex) {
            auditService.logDecision(userId, resourceId, action, AccessDecision.DENY);
            throw ex;
        }
    }
}
