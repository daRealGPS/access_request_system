package io.github.darealgps.access_request_system.dto.resource;

import java.time.Instant;

public record ResourceResponse(
        Long id,
        String name,
        String description,
        boolean approvalRequired,
        Integer defaultExpiryDays,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}