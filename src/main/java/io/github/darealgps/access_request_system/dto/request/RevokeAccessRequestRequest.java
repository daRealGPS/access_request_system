package io.github.darealgps.access_request_system.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RevokeAccessRequestRequest(
        @NotBlank(message = "Notes are required for revocation")
        @Size(max = 5000, message = "Notes must be at most 5000 characters")
        String notes
) {
}