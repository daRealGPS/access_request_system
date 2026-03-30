package io.github.darealgps.access_request_system.dto.request;

import io.github.darealgps.access_request_system.entity.RequestStatus;

import java.time.Instant;

public record AccessRequestResponse(
        Long id,
        Long requestorId,
        String requestorUsername,
        Long resourceId,
        String resourceName,
        String justification,
        RequestStatus status,
        Instant submittedAt,
        Instant decidedAt,
        Instant provisionedAt,
        Instant revokedAt,
        Instant expiryAt,
        Instant lastModifiedAt
) {
}