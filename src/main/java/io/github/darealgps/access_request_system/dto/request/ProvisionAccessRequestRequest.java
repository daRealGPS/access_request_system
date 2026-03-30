package io.github.darealgps.access_request_system.dto.request;

import jakarta.validation.constraints.Size;

public record ProvisionAccessRequestRequest(
        @Size(max = 5000, message = "Notes must be at most 5000 characters")
        String notes
) {
}