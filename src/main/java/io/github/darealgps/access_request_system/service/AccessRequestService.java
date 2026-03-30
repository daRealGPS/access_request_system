package io.github.darealgps.access_request_system.service;

import io.github.darealgps.access_request_system.dto.request.AccessRequestResponse;
import io.github.darealgps.access_request_system.dto.request.CreateAccessRequestRequest;
import io.github.darealgps.access_request_system.entity.AccessRequest;
import io.github.darealgps.access_request_system.entity.AppUser;
import io.github.darealgps.access_request_system.entity.RequestStatus;
import io.github.darealgps.access_request_system.entity.Resource;
import io.github.darealgps.access_request_system.entity.RoleType;
import io.github.darealgps.access_request_system.mapper.AccessRequestMapper;
import io.github.darealgps.access_request_system.repository.AccessRequestRepository;
import io.github.darealgps.access_request_system.repository.AccessRequestSpecifications;
import io.github.darealgps.access_request_system.repository.AppUserRepository;
import io.github.darealgps.access_request_system.repository.ResourceRepository;
import io.github.darealgps.access_request_system.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional
public class AccessRequestService {

    private final AccessRequestRepository accessRequestRepository;
    private final AppUserRepository appUserRepository;
    private final ResourceRepository resourceRepository;
    private final AccessRequestMapper accessRequestMapper;
    private final AuditService auditService;

    public AccessRequestService(
            AccessRequestRepository accessRequestRepository,
            AppUserRepository appUserRepository,
            ResourceRepository resourceRepository,
            AccessRequestMapper accessRequestMapper,
            AuditService auditService
    ) {
        this.accessRequestRepository = accessRequestRepository;
        this.appUserRepository = appUserRepository;
        this.resourceRepository = resourceRepository;
        this.accessRequestMapper = accessRequestMapper;
        this.auditService = auditService;
    }

    public AccessRequestResponse createRequest(UserPrincipal currentUser, CreateAccessRequestRequest request) {
        AppUser requestor = getActiveUserOrThrow(currentUser.getId());

        Resource resource = resourceRepository.findById(request.resourceId())
                .orElseThrow(() -> new EntityNotFoundException("Resource not found"));

        if (!resource.isActive()) {
            throw new IllegalArgumentException("Cannot request an inactive resource");
        }

        AccessRequest accessRequest = new AccessRequest();
        accessRequest.setRequestor(requestor);
        accessRequest.setResource(resource);
        accessRequest.setJustification(request.justification().trim());

        if (resource.isApprovalRequired()) {
            accessRequest.setStatus(RequestStatus.SUBMITTED);
        } else {
            accessRequest.setStatus(RequestStatus.APPROVED);
            accessRequest.setDecidedAt(Instant.now());
        }

        AccessRequest savedRequest = accessRequestRepository.save(accessRequest);

        auditService.log(
                requestor,
                "ACCESS_REQUEST_CREATED",
                "ACCESS_REQUEST",
                savedRequest.getId(),
                "Resource=" + resource.getName() + ", status=" + savedRequest.getStatus(),
                true
        );

        if (!resource.isApprovalRequired()) {
            auditService.log(
                    requestor,
                    "ACCESS_REQUEST_AUTO_APPROVED",
                    "ACCESS_REQUEST",
                    savedRequest.getId(),
                    "Resource does not require approval",
                    true
            );
        }

        return accessRequestMapper.toResponse(savedRequest);
    }

    @Transactional(readOnly = true)
    public AccessRequestResponse getRequestById(UserPrincipal currentUser, Long requestId) {
        AccessRequest accessRequest = accessRequestRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("Access request not found"));

        ensureCanView(currentUser, accessRequest);
        return accessRequestMapper.toResponse(accessRequest);
    }

    @Transactional(readOnly = true)
    public Page<AccessRequestResponse> getRequests(
            UserPrincipal currentUser,
            RequestStatus status,
            Long requestorId,
            Long resourceId,
            Instant submittedFrom,
            Instant submittedTo,
            Pageable pageable
    ) {
        Specification<AccessRequest> specification = Specification.allOf(
                AccessRequestSpecifications.hasStatus(status),
                AccessRequestSpecifications.hasResourceId(resourceId),
                AccessRequestSpecifications.submittedAtOnOrAfter(submittedFrom),
                AccessRequestSpecifications.submittedAtOnOrBefore(submittedTo)

        );
        if (currentUser.getRole() == RoleType.ADMIN) {
            specification = specification.and(AccessRequestSpecifications.hasRequestorId(requestorId));
        } else if (currentUser.getRole() == RoleType.MANAGER) {
            if (requestorId != null && !canManagerViewRequestor(currentUser.getId(), requestorId)) {
                throw new AccessDeniedException("Managers can only view their own requests or direct reports");
            }

            specification = specification
                    .and(AccessRequestSpecifications.visibleToManager(currentUser.getId()))
                    .and(AccessRequestSpecifications.hasRequestorId(requestorId));
        } else {
            if (requestorId != null && !requestorId.equals(currentUser.getId())) {
                throw new AccessDeniedException("Employees can only view their own requests");
            }

            specification = specification.and(AccessRequestSpecifications.hasRequestorId(currentUser.getId()));
        }

        return accessRequestRepository.findAll(specification, pageable)
                .map(accessRequestMapper::toResponse);
    }

    private AppUser getActiveUserOrThrow(Long userId) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (!user.isActive()) {
            throw new AccessDeniedException("Inactive users cannot perform this action");
        }

        return user;
    }

    private void ensureCanView(UserPrincipal currentUser, AccessRequest accessRequest) {
        if (currentUser.getRole() == RoleType.ADMIN) {
            return;
        }

        Long requestorId = accessRequest.getRequestor().getId();

        if (currentUser.getRole() == RoleType.EMPLOYEE) {
            if (!requestorId.equals(currentUser.getId())) {
                throw new AccessDeniedException("Employees can only view their own requests");
            }
            return;
        }

        if (!canManagerViewRequestor(currentUser.getId(), requestorId)) {
            throw new AccessDeniedException("Managers can only view their own requests or direct reports");
        }
    }

    private boolean canManagerViewRequestor(Long managerId, Long requestorId) {
        if (managerId.equals(requestorId)) {
            return true;
        }

        AppUser requestor = appUserRepository.findById(requestorId)
                .orElseThrow(() -> new EntityNotFoundException("Requestor not found"));

        return requestor.getManager() != null && requestor.getManager().getId().equals(managerId);
    }
}