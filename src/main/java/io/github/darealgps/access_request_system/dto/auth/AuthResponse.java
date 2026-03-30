package io.github.darealgps.access_request_system.dto.auth;

import io.github.darealgps.access_request_system.entity.RoleType;

public record AuthResponse(
        String token,
        Long userId,
        String username,
        RoleType role
) {
}