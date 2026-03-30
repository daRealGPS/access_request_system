package io.github.darealgps.access_request_system.service;

import io.github.darealgps.access_request_system.dto.request.AccessRequestResponse;
import io.github.darealgps.access_request_system.dto.request.ApproveAccessRequestRequest;
import io.github.darealgps.access_request_system.dto.request.ProvisionAccessRequestRequest;
import io.github.darealgps.access_request_system.dto.request.RejectAccessRequestRequest;
import io.github.darealgps.access_request_system.dto.request.RevokeAccessRequestRequest;
import io.github.darealgps.access_request_system.entity.AccessRequest;
import io.github.darealgps.access_request_system.entity.AppUser;
import io.github.darealgps.access_request_system.entity.Approval;
import io.github.darealgps.access_request_system.entity.ApprovalDecision;
import io.github.darealgps.access_request_system.entity.ProvisioningAction;
import io.github.darealgps.access_request_system.entity.ProvisioningEvent;
import io.github.darealgps.access_request_system.entity.RequestStatus;
import io.github.darealgps.access_request_system.entity.RoleType;
import io.github.darealgps.access_request_system.exception.InvalidStateTransitionException;
import io.github.darealgps.access_request_system.mapper.AccessRequestMapper;
import io.github.darealgps.access_request_system.repository.AccessRequestRepository;
import io.github.darealgps.access_request_system.repository.AppUserRepository;
import io.github.darealgps.access_request_system.repository.ApprovalRepository;
import io.github.darealgps.access_request_system.repository.ProvisioningEventRepository;
import io.github.darealgps.access_request_system.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@Transactional
public class AccessRequestActionService {

    private final AccessRequestRepository accessRequestRepository;
    private final AppUserRepository appUserRepository;
    private final ApprovalRepository approvalRepository;
    private final ProvisioningEventRepository provisioningEventRepository;
    private final AccessRequestMapper accessRequestMapper;
    private final AuditService auditService;

    public AccessRequestActionService(
            AccessRequestRepository accessRequestRepository,
            AppUserRepository appUserRepository,
            ApprovalRepository approvalRepository,
            ProvisioningEventRepository provisioningEventRepository,
            AccessRequestMapper accessRequestMapper,
            AuditService auditService
    ) {
        this.accessRequestRepository = accessRequestRepository;
        this.appUserRepository = appUserRepository;
        this.approvalRepository = approvalRepository;
        this.provisioningEventRepository = provisioningEventRepository;
        this.accessRequestMapper = accessRequestMapper;
        this.auditService = auditService;
    }

    public AccessRequestResponse approveRequest(
            UserPrincipal currentUser,
            Long requestId,
            ApproveAccessRequestRequest request
    ) {
        AccessRequest accessRequest = getAccessRequestOrThrow(requestId);
        AppUser actor = getActiveActorOrThrow(currentUser.getId());

        ensureSubmitted(accessRequest);
        ensureCanApprove(actor, accessRequest);

        Approval approval = new Approval();
        approval.setAccessRequest(accessRequest);
        approval.setApprover(actor);
        approval.setDecision(ApprovalDecision.APPROVED);
        approval.setDecisionNotes(trimToNull(request.decisionNotes()));
        approvalRepository.save(approval);

        accessRequest.setStatus(RequestStatus.APPROVED);
        accessRequest.setDecidedAt(Instant.now());

        auditService.log(
                actor,
                "ACCESS_REQUEST_APPROVED",
                "ACCESS_REQUEST",
                accessRequest.getId(),
                "Approved request for resource=" + accessRequest.getResource().getName(),
                true
        );

        return accessRequestMapper.toResponse(accessRequest);
    }

    public AccessRequestResponse rejectRequest(
            UserPrincipal currentUser,
            Long requestId,
            RejectAccessRequestRequest request
    ) {
        AccessRequest accessRequest = getAccessRequestOrThrow(requestId);
        AppUser actor = getActiveActorOrThrow(currentUser.getId());

        ensureSubmitted(accessRequest);
        ensureCanApprove(actor, accessRequest);

        Approval approval = new Approval();
        approval.setAccessRequest(accessRequest);
        approval.setApprover(actor);
        approval.setDecision(ApprovalDecision.REJECTED);
        approval.setDecisionNotes(request.decisionNotes().trim());
        approvalRepository.save(approval);

        accessRequest.setStatus(RequestStatus.REJECTED);
        accessRequest.setDecidedAt(Instant.now());

        auditService.log(
                actor,
                "ACCESS_REQUEST_REJECTED",
                "ACCESS_REQUEST",
                accessRequest.getId(),
                "Rejected request for resource=" + accessRequest.getResource().getName(),
                true
        );

        return accessRequestMapper.toResponse(accessRequest);
    }

    public AccessRequestResponse provisionRequest(
            UserPrincipal currentUser,
            Long requestId,
            ProvisionAccessRequestRequest request
    ) {
        AccessRequest accessRequest = getAccessRequestOrThrow(requestId);
        AppUser actor = getActiveActorOrThrow(currentUser.getId());

        ensureApproved(accessRequest);
        ensureAdmin(actor);

        Instant now = Instant.now();

        ProvisioningEvent event = new ProvisioningEvent();
        event.setAccessRequest(accessRequest);
        event.setActor(actor);
        event.setAction(ProvisioningAction.PROVISIONED);
        event.setNotes(trimToNull(request.notes()));
        provisioningEventRepository.save(event);

        accessRequest.setStatus(RequestStatus.PROVISIONED);
        accessRequest.setProvisionedAt(now);
        accessRequest.setExpiryAt(now.plus(accessRequest.getResource().getDefaultExpiryDays(), ChronoUnit.DAYS));

        auditService.log(
                actor,
                "ACCESS_REQUEST_PROVISIONED",
                "ACCESS_REQUEST",
                accessRequest.getId(),
                "Provisioned request with expiryAt=" + accessRequest.getExpiryAt(),
                true
        );

        return accessRequestMapper.toResponse(accessRequest);
    }

    public AccessRequestResponse revokeRequest(
            UserPrincipal currentUser,
            Long requestId,
            RevokeAccessRequestRequest request
    ) {
        AccessRequest accessRequest = getAccessRequestOrThrow(requestId);
        AppUser actor = getActiveActorOrThrow(currentUser.getId());

        ensureProvisioned(accessRequest);
        ensureAdmin(actor);

        ProvisioningEvent event = new ProvisioningEvent();
        event.setAccessRequest(accessRequest);
        event.setActor(actor);
        event.setAction(ProvisioningAction.REVOKED);
        event.setNotes(request.notes().trim());
        provisioningEventRepository.save(event);

        accessRequest.setStatus(RequestStatus.REVOKED);
        accessRequest.setRevokedAt(Instant.now());

        auditService.log(
                actor,
                "ACCESS_REQUEST_REVOKED",
                "ACCESS_REQUEST",
                accessRequest.getId(),
                "Revoked provisioned access",
                true
        );

        return accessRequestMapper.toResponse(accessRequest);
    }

    private AccessRequest getAccessRequestOrThrow(Long requestId) {
        return accessRequestRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("Access request not found"));
    }

    private AppUser getActiveActorOrThrow(Long actorId) {
        AppUser actor = appUserRepository.findById(actorId)
                .orElseThrow(() -> new EntityNotFoundException("Actor not found"));

        if (!actor.isActive()) {
            throw new AccessDeniedException("Inactive users cannot perform this action");
        }

        return actor;
    }

    private void ensureCanApprove(AppUser actor, AccessRequest accessRequest) {
        RoleType actorRole = actor.getRole().getName();

        if (actorRole == RoleType.ADMIN) {
            return;
        }

        if (actorRole != RoleType.MANAGER) {
            throw new AccessDeniedException("Only managers or admins can approve or reject requests");
        }

        AppUser requestor = accessRequest.getRequestor();
        AppUser manager = requestor.getManager();

        if (manager == null || !manager.getId().equals(actor.getId())) {
            throw new AccessDeniedException("Managers can only approve or reject requests for their direct reports");
        }
    }

    private void ensureAdmin(AppUser actor) {
        if (actor.getRole().getName() != RoleType.ADMIN) {
            throw new AccessDeniedException("Only admins can perform this action");
        }
    }

    private void ensureSubmitted(AccessRequest accessRequest) {
        if (accessRequest.getStatus() != RequestStatus.SUBMITTED) {
            throw new InvalidStateTransitionException(
                    "Only SUBMITTED requests can be approved or rejected. Current status: " + accessRequest.getStatus()
            );
        }
    }

    private void ensureApproved(AccessRequest accessRequest) {
        if (accessRequest.getStatus() != RequestStatus.APPROVED) {
            throw new InvalidStateTransitionException(
                    "Only APPROVED requests can be provisioned. Current status: " + accessRequest.getStatus()
            );
        }
    }

    private void ensureProvisioned(AccessRequest accessRequest) {
        if (accessRequest.getStatus() != RequestStatus.PROVISIONED) {
            throw new InvalidStateTransitionException(
                    "Only PROVISIONED requests can be revoked. Current status: " + accessRequest.getStatus()
            );
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}