package io.github.darealgps.access_request_system.dto.user;

import jakarta.validation.constraints.NotNull;

public record UpdateUserManagerRequest(
        @NotNull(message = "Manager id is required")
        Long managerId
) {
}