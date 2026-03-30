package io.github.darealgps.access_request_system.service;

import io.github.darealgps.access_request_system.dto.audit.AuditLogResponse;
import io.github.darealgps.access_request_system.entity.AuditLog;
import io.github.darealgps.access_request_system.mapper.AuditLogMapper;
import io.github.darealgps.access_request_system.repository.AuditLogRepository;
import io.github.darealgps.access_request_system.repository.AuditLogSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final AuditLogMapper auditLogMapper;

    public AuditLogService(AuditLogRepository auditLogRepository, AuditLogMapper auditLogMapper) {
        this.auditLogRepository = auditLogRepository;
        this.auditLogMapper = auditLogMapper;
    }

    public Page<AuditLogResponse> getAuditLogs(
            String action,
            Long actorId,
            Boolean success,
            Instant createdFrom,
            Instant createdTo,
            Pageable pageable
    ) {
        Specification<AuditLog> specification = Specification.allOf(
                AuditLogSpecifications.hasAction(action),
                AuditLogSpecifications.hasActorId(actorId),
                AuditLogSpecifications.hasSuccess(success),
                AuditLogSpecifications.createdAtOnOrAfter(createdFrom),
                AuditLogSpecifications.createdAtOnOrBefore(createdTo)
        );

        return auditLogRepository.findAll(specification, pageable)
                .map(auditLogMapper::toResponse);
    }
}