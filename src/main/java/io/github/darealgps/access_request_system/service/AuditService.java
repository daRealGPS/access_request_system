package io.github.darealgps.access_request_system.service;

import io.github.darealgps.access_request_system.entity.AppUser;
import io.github.darealgps.access_request_system.entity.AuditLog;
import io.github.darealgps.access_request_system.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(
            AppUser actor,
            String action,
            String targetType,
            Long targetId,
            String details,
            boolean success
    ) {
        AuditLog auditLog = new AuditLog();
        auditLog.setActor(actor);
        auditLog.setAction(action);
        auditLog.setTargetType(targetType);
        auditLog.setTargetId(targetId);
        auditLog.setDetails(details);
        auditLog.setSuccess(success);

        auditLogRepository.save(auditLog);
    }
} 