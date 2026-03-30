package io.github.darealgps.access_request_system.service;

import io.github.darealgps.access_request_system.entity.AccessRequest;
import io.github.darealgps.access_request_system.entity.ProvisioningAction;
import io.github.darealgps.access_request_system.entity.ProvisioningEvent;
import io.github.darealgps.access_request_system.entity.RequestStatus;
import io.github.darealgps.access_request_system.repository.AccessRequestRepository;
import io.github.darealgps.access_request_system.repository.ProvisioningEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class AccessExpiryService {

    private final AccessRequestRepository accessRequestRepository;
    private final ProvisioningEventRepository provisioningEventRepository;
    private final AuditService auditService;

    public AccessExpiryService(
            AccessRequestRepository accessRequestRepository,
            ProvisioningEventRepository provisioningEventRepository,
            AuditService auditService
    ) {
        this.accessRequestRepository = accessRequestRepository;
        this.provisioningEventRepository = provisioningEventRepository;
        this.auditService = auditService;
    }

    public int expireOverdueRequests() {
        Instant now = Instant.now();

        List<AccessRequest> overdueRequests =
                accessRequestRepository.findByStatusAndExpiryAtBefore(RequestStatus.PROVISIONED, now);

        for (AccessRequest accessRequest : overdueRequests) {
            accessRequest.setStatus(RequestStatus.EXPIRED);

            ProvisioningEvent event = new ProvisioningEvent();
            event.setAccessRequest(accessRequest);
            event.setActor(null);
            event.setAction(ProvisioningAction.EXPIRED);
            event.setNotes("Expired automatically by scheduler");
            provisioningEventRepository.save(event);

            auditService.log(
                    null,
                    "ACCESS_REQUEST_EXPIRED",
                    "ACCESS_REQUEST",
                    accessRequest.getId(),
                    "Expired automatically at scheduler run",
                    true
            );
        }

        return overdueRequests.size();
    }
}