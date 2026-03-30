package io.github.darealgps.access_request_system.mapper;

import io.github.darealgps.access_request_system.dto.request.AccessRequestResponse;
import io.github.darealgps.access_request_system.entity.AccessRequest;
import org.springframework.stereotype.Component;

@Component
public class AccessRequestMapper {

    public AccessRequestResponse toResponse(AccessRequest accessRequest) {
        return new AccessRequestResponse(
                accessRequest.getId(),
                accessRequest.getRequestor().getId(),
                accessRequest.getRequestor().getUsername(),
                accessRequest.getResource().getId(),
                accessRequest.getResource().getName(),
                accessRequest.getJustification(),
                accessRequest.getStatus(),
                accessRequest.getSubmittedAt(),
                accessRequest.getDecidedAt(),
                accessRequest.getProvisionedAt(),
                accessRequest.getRevokedAt(),
                accessRequest.getExpiryAt(),
                accessRequest.getLastModifiedAt()
        );
    }
}