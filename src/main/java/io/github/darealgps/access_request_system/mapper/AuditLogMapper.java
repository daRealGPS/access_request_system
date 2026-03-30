package io.github.darealgps.access_request_system.mapper;

import io.github.darealgps.access_request_system.dto.audit.AuditLogResponse;
import io.github.darealgps.access_request_system.entity.AppUser;
import io.github.darealgps.access_request_system.entity.AuditLog;
import org.springframework.stereotype.Component;

@Component
public class AuditLogMapper {

    public AuditLogResponse toResponse(AuditLog auditLog) {
        AppUser actor = auditLog.getActor();

        return new AuditLogResponse(
                auditLog.getId(),
                actor != null ? actor.getId() : null,
                actor != null ? actor.getUsername() : null,
                auditLog.getAction(),
                auditLog.getTargetType(),
                auditLog.getTargetId(),
                auditLog.getDetails(),
                auditLog.isSuccess(),
                auditLog.getCreatedAt()
        );
    }
}