package com.example.pbac.resource;

import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.example.pbac.domain.model.ProtectedResource;
import com.example.pbac.domain.repository.ProtectedResourceRepository;
import com.example.pbac.resource.dto.ResourceRequest;

@Service
public class ResourceService {

    private final ProtectedResourceRepository protectedResourceRepository;

    public ResourceService(ProtectedResourceRepository protectedResourceRepository) {
        this.protectedResourceRepository = protectedResourceRepository;
    }

    public ProtectedResource create(ResourceRequest request) {
        ProtectedResource resource = new ProtectedResource();
        resource.setType(request.getType());
        resource.setOwnerId(request.getOwnerId());
        resource.setDepartment(request.getDepartment());
        return protectedResourceRepository.save(resource);
    }

    public List<ProtectedResource> listAll() {
        return protectedResourceRepository.findAll();
    }

    public Page<ProtectedResource> search(String type, String department, Long ownerId, Pageable pageable) {
        Specification<ProtectedResource> specification = Specification.where(null);

        if (StringUtils.hasText(type)) {
            String typeFilter = type.toLowerCase();
            specification = specification.and((root, query, cb) -> cb.equal(
                    cb.lower(root.get("type")),
                    typeFilter));
        }

        if (StringUtils.hasText(department)) {
            String departmentFilter = department.toLowerCase();
            specification = specification.and((root, query, cb) -> cb.equal(
                    cb.lower(root.get("department")),
                    departmentFilter));
        }

        if (ownerId != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("ownerId"), ownerId));
        }

        return protectedResourceRepository.findAll(specification, Objects.requireNonNull(pageable));
    }
}
