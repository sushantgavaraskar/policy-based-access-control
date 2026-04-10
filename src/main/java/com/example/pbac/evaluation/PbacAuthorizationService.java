package com.example.pbac.evaluation;

import java.util.Objects;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.example.pbac.domain.model.AccessDecision;
import com.example.pbac.domain.model.AppUser;
import com.example.pbac.domain.repository.AppUserRepository;

@Service
public class PbacAuthorizationService {

    private final AppUserRepository appUserRepository;
    private final AccessEvaluationService accessEvaluationService;

    public PbacAuthorizationService(AppUserRepository appUserRepository, AccessEvaluationService accessEvaluationService) {
        this.appUserRepository = appUserRepository;
        this.accessEvaluationService = accessEvaluationService;
    }

    public boolean check(Authentication authentication, Long resourceId, String action) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        AppUser user = appUserRepository.findByUsername(authentication.getName()).orElse(null);
        if (user == null) {
            return false;
        }

        return accessEvaluationService.evaluateAccess(
            Objects.requireNonNull(user.getId()),
            Objects.requireNonNull(resourceId),
            Objects.requireNonNull(action)) == AccessDecision.ALLOW;
    }
}
