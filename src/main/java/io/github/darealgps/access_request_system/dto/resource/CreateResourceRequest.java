package io.github.darealgps.access_request_system.dto.resource;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateResourceRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,

        @Size(max = 5000, message = "Description must be at most 5000 characters")
        String description,

        Boolean approvalRequired,

        @NotNull(message = "Default expiry days is required")
        @Positive(message = "Default expiry days must be greater than 0")
        Integer defaultExpiryDays,

        Boolean active
) {
}