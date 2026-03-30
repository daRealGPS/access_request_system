package io.github.darealgps.access_request_system.mapper;

import io.github.darealgps.access_request_system.dto.resource.ResourceResponse;
import io.github.darealgps.access_request_system.entity.Resource;
import org.springframework.stereotype.Component;

@Component
public class ResourceMapper {

    public ResourceResponse toResponse(Resource resource) {
        return new ResourceResponse(
                resource.getId(),
                resource.getName(),
                resource.getDescription(),
                resource.isApprovalRequired(),
                resource.getDefaultExpiryDays(),
                resource.isActive(),
                resource.getCreatedAt(),
                resource.getUpdatedAt()
        );
    }
}