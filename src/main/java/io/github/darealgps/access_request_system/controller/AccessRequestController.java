package io.github.darealgps.access_request_system.controller;

import io.github.darealgps.access_request_system.dto.request.AccessRequestResponse;
import io.github.darealgps.access_request_system.dto.request.ApproveAccessRequestRequest;
import io.github.darealgps.access_request_system.dto.request.CreateAccessRequestRequest;
import io.github.darealgps.access_request_system.dto.request.ProvisionAccessRequestRequest;
import io.github.darealgps.access_request_system.dto.request.RejectAccessRequestRequest;
import io.github.darealgps.access_request_system.dto.request.RevokeAccessRequestRequest;
import io.github.darealgps.access_request_system.entity.RequestStatus;
import io.github.darealgps.access_request_system.security.UserPrincipal;
import io.github.darealgps.access_request_system.service.AccessRequestActionService;
import io.github.darealgps.access_request_system.service.AccessRequestService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/requests")
public class AccessRequestController {

    private final AccessRequestService accessRequestService;
    private final AccessRequestActionService accessRequestActionService;

    public AccessRequestController(
            AccessRequestService accessRequestService,
            AccessRequestActionService accessRequestActionService
    ) {
        this.accessRequestService = accessRequestService;
        this.accessRequestActionService = accessRequestActionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccessRequestResponse createRequest(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody CreateAccessRequestRequest request
    ) {
        return accessRequestService.createRequest(currentUser, request);
    }

    @GetMapping("/{id}")
    public AccessRequestResponse getRequestById(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id
    ) {
        return accessRequestService.getRequestById(currentUser, id);
    }

    @GetMapping
    public Page<AccessRequestResponse> getRequests(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) Long requestorId,
            @RequestParam(required = false) Long resourceId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant submittedFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant submittedTo,
            @PageableDefault(size = 20, sort = "submittedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return accessRequestService.getRequests(
                currentUser,
                status,
                requestorId,
                resourceId,
                submittedFrom,
                submittedTo,
                pageable
        );
    }

    @PatchMapping("/{id}/approve")
    public AccessRequestResponse approveRequest(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody ApproveAccessRequestRequest request
    ) {
        return accessRequestActionService.approveRequest(currentUser, id, request);
    }

    @PatchMapping("/{id}/reject")
    public AccessRequestResponse rejectRequest(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody RejectAccessRequestRequest request
    ) {
        return accessRequestActionService.rejectRequest(currentUser, id, request);
    }

    @PatchMapping("/{id}/provision")
    public AccessRequestResponse provisionRequest(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody ProvisionAccessRequestRequest request
    ) {
        return accessRequestActionService.provisionRequest(currentUser, id, request);
    }

    @PatchMapping("/{id}/revoke")
    public AccessRequestResponse revokeRequest(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long id,
            @Valid @RequestBody RevokeAccessRequestRequest request
    ) {
        return accessRequestActionService.revokeRequest(currentUser, id, request);
    }
}