package io.github.darealgps.access_request_system.service;

import io.github.darealgps.access_request_system.dto.resource.CreateResourceRequest;
import io.github.darealgps.access_request_system.dto.resource.ResourceResponse;
import io.github.darealgps.access_request_system.dto.resource.UpdateResourceRequest;
import io.github.darealgps.access_request_system.entity.Resource;
import io.github.darealgps.access_request_system.exception.DuplicateRecordException;
import io.github.darealgps.access_request_system.mapper.ResourceMapper;
import io.github.darealgps.access_request_system.repository.ResourceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final ResourceMapper resourceMapper;

    public ResourceService(ResourceRepository resourceRepository, ResourceMapper resourceMapper) {
        this.resourceRepository = resourceRepository;
        this.resourceMapper = resourceMapper;
    }

    @Transactional(readOnly = true)
    public List<ResourceResponse> getAllResources() {
        return resourceRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(resourceMapper::toResponse)
                .toList();
    }

    public ResourceResponse createResource(CreateResourceRequest request) {
        if (resourceRepository.existsByName(request.name().trim())) {
            throw new DuplicateRecordException("Resource name already exists");
        }

        Resource resource = new Resource();
        resource.setName(request.name().trim());
        resource.setDescription(request.description());
        resource.setApprovalRequired(request.approvalRequired() != null ? request.approvalRequired() : true);
        resource.setDefaultExpiryDays(request.defaultExpiryDays());
        resource.setActive(request.active() != null ? request.active() : true);

        Resource savedResource = resourceRepository.save(resource);
        return resourceMapper.toResponse(savedResource);
    }

    public ResourceResponse updateResource(Long resourceId, UpdateResourceRequest request) {
        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new EntityNotFoundException("Resource not found"));

        if (request.name() != null) {
            String trimmedName = request.name().trim();
            if (!trimmedName.equals(resource.getName()) && resourceRepository.existsByName(trimmedName)) {
                throw new DuplicateRecordException("Resource name already exists");
            }
            resource.setName(trimmedName);
        }

        if (request.description() != null) {
            resource.setDescription(request.description());
        }

        if (request.approvalRequired() != null) {
            resource.setApprovalRequired(request.approvalRequired());
        }

        if (request.defaultExpiryDays() != null) {
            resource.setDefaultExpiryDays(request.defaultExpiryDays());
        }

        if (request.active() != null) {
            resource.setActive(request.active());
        }

        return resourceMapper.toResponse(resource);
    }
}