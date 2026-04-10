package com.example.pbac.evaluation;

import java.util.Objects;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pbac.domain.model.AccessDecision;
import com.example.pbac.domain.model.AppUser;
import com.example.pbac.domain.repository.AppUserRepository;
import com.example.pbac.evaluation.dto.AccessCheckRequest;
import com.example.pbac.evaluation.dto.AccessCheckMeRequest;
import com.example.pbac.evaluation.dto.AccessCheckResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/access")
@Validated
public class AccessController {

    private final AccessEvaluationService accessEvaluationService;
    private final AppUserRepository appUserRepository;

    public AccessController(AccessEvaluationService accessEvaluationService,
                            AppUserRepository appUserRepository) {
        this.accessEvaluationService = accessEvaluationService;
        this.appUserRepository = appUserRepository;
    }

    @PostMapping("/check")
    public ResponseEntity<AccessCheckResponse> check(@Valid @RequestBody AccessCheckRequest request) {
        AccessDecision decision = accessEvaluationService.evaluateAccess(
                Objects.requireNonNull(request.getUserId()),
                Objects.requireNonNull(request.getResourceId()),
                Objects.requireNonNull(request.getAction()));

        return ResponseEntity.ok(new AccessCheckResponse(decision));
    }

    @PostMapping("/check/me")
    public ResponseEntity<AccessCheckResponse> checkForCurrentUser(@Valid @RequestBody AccessCheckMeRequest request,
                                                                   Authentication authentication) {
        AppUser appUser = appUserRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));

        AccessDecision decision = accessEvaluationService.evaluateAccess(
                Objects.requireNonNull(appUser.getId()),
                Objects.requireNonNull(request.getResourceId()),
                Objects.requireNonNull(request.getAction()));

        return ResponseEntity.ok(new AccessCheckResponse(decision));
    }
}
