package io.github.darealgps.access_request_system.dto.request;

import jakarta.validation.constraints.Size;

public record ApproveAccessRequestRequest(
        @Size(max = 5000, message = "Decision notes must be at most 5000 characters")
        String decisionNotes
) {
}