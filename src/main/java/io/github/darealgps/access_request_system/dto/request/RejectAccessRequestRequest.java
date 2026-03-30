package io.github.darealgps.access_request_system.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectAccessRequestRequest(
        @NotBlank(message = "Decision notes are required for rejection")
        @Size(max = 5000, message = "Decision notes must be at most 5000 characters")
        String decisionNotes
) {
}