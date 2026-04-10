package com.example.pbac.resource;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pbac.domain.model.ProtectedResource;
import com.example.pbac.domain.repository.ProtectedResourceRepository;

@RestController
@RequestMapping("/documents")
public class DocumentController {

    private final ProtectedResourceRepository protectedResourceRepository;

    public DocumentController(ProtectedResourceRepository protectedResourceRepository) {
        this.protectedResourceRepository = protectedResourceRepository;
    }

    @GetMapping("/{id}")
    @PreAuthorize("@pbacAuthorizationService.check(authentication, #id, 'READ')")
    public ResponseEntity<ProtectedResource> getDocument(@PathVariable @NonNull Long id) {
        return protectedResourceRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
