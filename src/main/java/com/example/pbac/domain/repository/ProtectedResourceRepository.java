package com.example.pbac.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.example.pbac.domain.model.ProtectedResource;

public interface ProtectedResourceRepository extends JpaRepository<ProtectedResource, Long>, JpaSpecificationExecutor<ProtectedResource> {
}
