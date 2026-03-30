package io.github.darealgps.access_request_system.dto.audit;

import java.time.Instant;

public record AuditLogResponse(
        Long id,
        Long actorId,
        String actorUsername,
        String action,
        String targetType,
        Long targetId,
        String details,
        boolean success,
        Instant createdAt
) {
}