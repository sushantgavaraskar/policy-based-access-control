package com.example.pbac.policy;

import java.util.List;
import java.util.Objects;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.example.pbac.domain.model.Policy;
import com.example.pbac.domain.model.PolicyEffect;
import com.example.pbac.domain.repository.PolicyRepository;
import com.example.pbac.policy.dto.PolicyRequest;
import com.example.pbac.policy.dto.PolicyUpdateRequest;

@Service
public class PolicyService {

    private final PolicyRepository policyRepository;

    public PolicyService(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    @CacheEvict(value = "policies", allEntries = true)
    public Policy create(PolicyRequest request) {
        Policy policy = new Policy();
        policy.setName(request.getName());
        policy.setEffect(request.getEffect());
        policy.setConditionExpression(request.getConditionExpression());
        policy.setEnabled(request.isEnabled());
        return policyRepository.save(policy);
    }

    public List<Policy> listAll() {
        return policyRepository.findAll();
    }

    public Page<Policy> search(String name, PolicyEffect effect, Boolean enabled, Pageable pageable) {
        Specification<Policy> specification = Specification.where(null);

        if (StringUtils.hasText(name)) {
            String nameFilter = name.toLowerCase();
            specification = specification.and((root, query, cb) -> cb.like(
                    cb.lower(root.get("name")),
                    "%" + nameFilter + "%"));
        }

        if (effect != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("effect"), effect));
        }

        if (enabled != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("enabled"), enabled));
        }

        return policyRepository.findAll(specification, Objects.requireNonNull(pageable));
    }

    @CacheEvict(value = "policies", allEntries = true)
    public Policy update(Long id, PolicyUpdateRequest request) {
        Policy policy = policyRepository.findById(Objects.requireNonNull(id))
                .orElseThrow(() -> new IllegalArgumentException("Policy not found: " + id));

        policy.setName(request.getName());
        policy.setEffect(request.getEffect());
        policy.setConditionExpression(request.getConditionExpression());
        policy.setEnabled(request.isEnabled());

        return policyRepository.save(policy);
    }

    @CacheEvict(value = "policies", allEntries = true)
    public void delete(Long id) {
        Long nonNullId = Objects.requireNonNull(id);
        if (!policyRepository.existsById(nonNullId)) {
            throw new IllegalArgumentException("Policy not found: " + id);
        }
        policyRepository.deleteById(nonNullId);
    }

    @Cacheable("policies")
    public List<Policy> listActivePolicies() {
        return policyRepository.findByEnabledTrueOrderByIdAsc();
    }
}
