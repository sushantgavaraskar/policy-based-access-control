package com.example.pbac.bootstrap;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.pbac.domain.model.AppUser;
import com.example.pbac.domain.model.Policy;
import com.example.pbac.domain.model.PolicyEffect;
import com.example.pbac.domain.model.ProtectedResource;
import com.example.pbac.domain.model.Role;
import com.example.pbac.domain.repository.AppUserRepository;
import com.example.pbac.domain.repository.PolicyRepository;
import com.example.pbac.domain.repository.ProtectedResourceRepository;
import com.example.pbac.domain.repository.RoleRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final AppUserRepository appUserRepository;
    private final ProtectedResourceRepository protectedResourceRepository;
    private final PolicyRepository policyRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           AppUserRepository appUserRepository,
                           ProtectedResourceRepository protectedResourceRepository,
                           PolicyRepository policyRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.appUserRepository = appUserRepository;
        this.protectedResourceRepository = protectedResourceRepository;
        this.policyRepository = policyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Role adminRole = roleRepository.findByName("ADMIN").orElseGet(() -> {
            Role role = new Role();
            role.setName("ADMIN");
            return roleRepository.save(role);
        });

        Role employeeRole = roleRepository.findByName("EMPLOYEE").orElseGet(() -> {
            Role role = new Role();
            role.setName("EMPLOYEE");
            return roleRepository.save(role);
        });

        if (appUserRepository.count() == 0) {
            AppUser admin = new AppUser();
            admin.setUsername("alice");
            admin.setPassword(passwordEncoder.encode("password"));
            admin.setRole(adminRole);
            admin.setDepartment("IT");
            admin.setLocation("HQ");

            AppUser employee = new AppUser();
            employee.setUsername("bob");
            employee.setPassword(passwordEncoder.encode("password"));
            employee.setRole(employeeRole);
            employee.setDepartment("SALES");
            employee.setLocation("BRANCH");

            appUserRepository.save(admin);
            appUserRepository.save(employee);
        }

        if (protectedResourceRepository.count() == 0) {
            AppUser bob = appUserRepository.findByUsername("bob").orElseThrow();

            ProtectedResource salesDocument = new ProtectedResource();
            salesDocument.setType("DOCUMENT");
            salesDocument.setOwnerId(bob.getId());
            salesDocument.setDepartment("SALES");

            ProtectedResource itDocument = new ProtectedResource();
            itDocument.setType("DOCUMENT");
            itDocument.setOwnerId(bob.getId());
            itDocument.setDepartment("IT");

            protectedResourceRepository.save(salesDocument);
            protectedResourceRepository.save(itDocument);
        }

        if (policyRepository.count() == 0) {
            Policy allowAdmins = new Policy();
            allowAdmins.setName("allow-admins");
            allowAdmins.setEffect(PolicyEffect.ALLOW);
            allowAdmins.setConditionExpression("user.role.name == 'ADMIN'");
            allowAdmins.setEnabled(true);

            Policy allowSameDepartmentRead = new Policy();
            allowSameDepartmentRead.setName("allow-department-read-before-18");
            allowSameDepartmentRead.setEffect(PolicyEffect.ALLOW);
            allowSameDepartmentRead.setConditionExpression(
                    "action == 'READ' and user.department == resource.department and currentTime < '18:00'");
            allowSameDepartmentRead.setEnabled(true);

            Policy denyCrossOwnerWrite = new Policy();
            denyCrossOwnerWrite.setName("deny-write-if-not-owner");
            denyCrossOwnerWrite.setEffect(PolicyEffect.DENY);
            denyCrossOwnerWrite.setConditionExpression("action == 'WRITE' and user.id != resource.ownerId");
            denyCrossOwnerWrite.setEnabled(true);

            policyRepository.save(allowAdmins);
            policyRepository.save(allowSameDepartmentRead);
            policyRepository.save(denyCrossOwnerWrite);
        }
    }
}
