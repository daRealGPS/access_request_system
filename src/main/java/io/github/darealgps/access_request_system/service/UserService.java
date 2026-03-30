package io.github.darealgps.access_request_system.service;

import io.github.darealgps.access_request_system.dto.user.CreateUserRequest;
import io.github.darealgps.access_request_system.dto.user.UpdateUserManagerRequest;
import io.github.darealgps.access_request_system.dto.user.UpdateUserStatusRequest;
import io.github.darealgps.access_request_system.dto.user.UserResponse;
import io.github.darealgps.access_request_system.entity.AppUser;
import io.github.darealgps.access_request_system.entity.Role;
import io.github.darealgps.access_request_system.entity.RoleType;
import io.github.darealgps.access_request_system.exception.DuplicateRecordException;
import io.github.darealgps.access_request_system.mapper.UserMapper;
import io.github.darealgps.access_request_system.repository.AppUserRepository;
import io.github.darealgps.access_request_system.repository.RoleRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {

    private final AppUserRepository appUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public UserService(
            AppUserRepository appUserRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            UserMapper userMapper
    ) {
        this.appUserRepository = appUserRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return appUserRepository.findAll(Sort.by(Sort.Direction.ASC, "username"))
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    public UserResponse createUser(CreateUserRequest request) {
        if (appUserRepository.existsByUsername(request.username())) {
            throw new DuplicateRecordException("Username already exists");
        }

        if (appUserRepository.existsByEmail(request.email())) {
            throw new DuplicateRecordException("Email already exists");
        }

        Role role = roleRepository.findByName(request.role())
                .orElseThrow(() -> new EntityNotFoundException("Role not found"));

        AppUser manager = resolveManager(request.managerId());

        AppUser user = new AppUser();
        user.setUsername(request.username().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setManager(manager);
        user.setActive(request.active() != null ? request.active() : true);

        AppUser savedUser = appUserRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    public UserResponse updateUserStatus(Long userId, UpdateUserStatusRequest request) {
        AppUser user = getUserOrThrow(userId);
        user.setActive(request.active());
        return userMapper.toResponse(user);
    }

    public UserResponse updateUserManager(Long userId, UpdateUserManagerRequest request) {
        if (userId.equals(request.managerId())) {
            throw new IllegalArgumentException("User cannot be their own manager");
        }

        AppUser user = getUserOrThrow(userId);
        AppUser manager = resolveManager(request.managerId());

        user.setManager(manager);
        return userMapper.toResponse(user);
    }

    private AppUser getUserOrThrow(Long userId) {
        return appUserRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    private AppUser resolveManager(Long managerId) {
        if (managerId == null) {
            return null;
        }

        AppUser manager = appUserRepository.findById(managerId)
                .orElseThrow(() -> new EntityNotFoundException("Manager not found"));

        RoleType managerRole = manager.getRole().getName();
        if (managerRole == RoleType.EMPLOYEE) {
            throw new IllegalArgumentException("Assigned manager must have MANAGER or ADMIN role");
        }

        return manager;
    }
}