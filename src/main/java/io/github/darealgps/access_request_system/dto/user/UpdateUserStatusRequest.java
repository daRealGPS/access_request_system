package io.github.darealgps.access_request_system.dto.user;

import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull(message = "Active flag is required")
        Boolean active
) {
}