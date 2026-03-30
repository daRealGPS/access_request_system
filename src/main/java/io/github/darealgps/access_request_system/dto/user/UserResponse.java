package io.github.darealgps.access_request_system.dto.user;

import io.github.darealgps.access_request_system.entity.RoleType;

import java.time.Instant;

public record UserResponse(
        Long id,
        String username,
        String email,
        boolean active,
        RoleType role,
        Long managerId,
        Instant createdAt,
        Instant updatedAt
) {
}