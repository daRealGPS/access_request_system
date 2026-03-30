package io.github.darealgps.access_request_system.dto.resource;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateResourceRequest(
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,

        @Size(max = 5000, message = "Description must be at most 5000 characters")
        String description,

        Boolean approvalRequired,

        @Positive(message = "Default expiry days must be greater than 0")
        Integer defaultExpiryDays,

        Boolean active
) {
}