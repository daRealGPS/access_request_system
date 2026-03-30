package io.github.darealgps.access_request_system.config;

import io.github.darealgps.access_request_system.entity.AppUser;
import io.github.darealgps.access_request_system.entity.Resource;
import io.github.darealgps.access_request_system.entity.Role;
import io.github.darealgps.access_request_system.entity.RoleType;
import io.github.darealgps.access_request_system.repository.AppUserRepository;
import io.github.darealgps.access_request_system.repository.ResourceRepository;
import io.github.darealgps.access_request_system.repository.RoleRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class DevDataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final AppUserRepository appUserRepository;
    private final ResourceRepository resourceRepository;
    private final PasswordEncoder passwordEncoder;

    public DevDataInitializer(
            RoleRepository roleRepository,
            AppUserRepository appUserRepository,
            ResourceRepository resourceRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.roleRepository = roleRepository;
        this.appUserRepository = appUserRepository;
        this.resourceRepository = resourceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Role adminRole = getRole(RoleType.ADMIN);
        Role managerRole = getRole(RoleType.MANAGER);
        Role employeeRole = getRole(RoleType.EMPLOYEE);

        AppUser admin = ensureUser("admin", "admin@example.com", "Password123!", adminRole, null);
        AppUser manager = ensureUser("manager", "manager@example.com", "Password123!", managerRole, admin);
        ensureUser("employee", "employee@example.com", "Password123!", employeeRole, manager);

        ensureResource("VPN", "Company VPN access", true, 30, true);
        ensureResource("GitLab", "Internal GitLab access", true, 90, true);
        ensureResource("Jira", "Project tracking system", true, 60, true);
    }

    private Role getRole(RoleType roleType) {
        return roleRepository.findByName(roleType)
                .orElseThrow(() -> new EntityNotFoundException("Role not found: " + roleType));
    }

    private AppUser ensureUser(
            String username,
            String email,
            String rawPassword,
            Role role,
            AppUser manager
    ) {
        return appUserRepository.findByUsername(username)
                .orElseGet(() -> {
                    AppUser user = new AppUser();
                    user.setUsername(username);
                    user.setEmail(email);
                    user.setPasswordHash(passwordEncoder.encode(rawPassword));
                    user.setRole(role);
                    user.setManager(manager);
                    user.setActive(true);
                    return appUserRepository.save(user);
                });
    }

    private void ensureResource(
            String name,
            String description,
            boolean approvalRequired,
            int defaultExpiryDays,
            boolean active
    ) {
        if (resourceRepository.existsByName(name)) {
            return;
        }

        Resource resource = new Resource();
        resource.setName(name);
        resource.setDescription(description);
        resource.setApprovalRequired(approvalRequired);
        resource.setDefaultExpiryDays(defaultExpiryDays);
        resource.setActive(active);

        resourceRepository.save(resource);
    }
}