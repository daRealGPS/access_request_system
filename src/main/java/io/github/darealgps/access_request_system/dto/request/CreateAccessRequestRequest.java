package io.github.darealgps.access_request_system.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAccessRequestRequest(
        @NotNull(message = "Resource id is required")
        Long resourceId,

        @NotBlank(message = "Justification is required")
        @Size(max = 5000, message = "Justification must be at most 5000 characters")
        String justification
) {
}