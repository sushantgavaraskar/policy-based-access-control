package com.example.pbac.user;

import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.example.pbac.domain.model.AppUser;
import com.example.pbac.domain.model.Role;
import com.example.pbac.domain.repository.AppUserRepository;
import com.example.pbac.domain.repository.RoleRepository;
import com.example.pbac.user.dto.UserCreateRequest;
import com.example.pbac.user.dto.UserResponse;

@Service
public class UserService {

    private final AppUserRepository appUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository appUserRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse create(UserCreateRequest request) {
        Role role = roleRepository.findById(Objects.requireNonNull(request.getRoleId()))
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + request.getRoleId()));

        AppUser appUser = new AppUser();
        appUser.setUsername(request.getUsername());
        appUser.setPassword(passwordEncoder.encode(request.getPassword()));
        appUser.setRole(role);
        appUser.setDepartment(request.getDepartment());
        appUser.setLocation(request.getLocation());

        AppUser saved = appUserRepository.save(appUser);
        return toResponse(saved);
    }

    public List<UserResponse> listAll() {
        return appUserRepository.findAll().stream().map(this::toResponse).toList();
    }

    public Page<UserResponse> search(String username, String department, String roleName, Pageable pageable) {
        Specification<AppUser> specification = Specification.where(null);

        if (StringUtils.hasText(username)) {
            String usernameFilter = username.toLowerCase();
            specification = specification.and((root, query, cb) -> cb.like(
                    cb.lower(root.get("username")),
                    "%" + usernameFilter + "%"));
        }

        if (StringUtils.hasText(department)) {
            String departmentFilter = department.toLowerCase();
            specification = specification.and((root, query, cb) -> cb.equal(
                    cb.lower(root.get("department")),
                    departmentFilter));
        }

        if (StringUtils.hasText(roleName)) {
            String roleFilter = roleName.toLowerCase();
            specification = specification.and((root, query, cb) -> cb.equal(
                    cb.lower(root.join("role").get("name")),
                    roleFilter));
        }

        return appUserRepository.findAll(specification, Objects.requireNonNull(pageable)).map(this::toResponse);
    }

    private UserResponse toResponse(AppUser user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setDepartment(user.getDepartment());
        response.setLocation(user.getLocation());
        response.setRoleId(user.getRole().getId());
        response.setRoleName(user.getRole().getName());
        return response;
    }
}
