package com.example.pbac.role;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.pbac.domain.model.Role;
import com.example.pbac.domain.repository.RoleRepository;
import com.example.pbac.role.dto.RoleRequest;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Role create(RoleRequest request) {
        Role role = roleRepository.findByName(request.getName()).orElseGet(Role::new);
        role.setName(request.getName());
        return roleRepository.save(role);
    }

    public List<Role> listAll() {
        return roleRepository.findAll();
    }
}
