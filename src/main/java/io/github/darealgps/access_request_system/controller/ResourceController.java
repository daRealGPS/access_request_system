package io.github.darealgps.access_request_system.controller;

import io.github.darealgps.access_request_system.dto.resource.CreateResourceRequest;
import io.github.darealgps.access_request_system.dto.resource.ResourceResponse;
import io.github.darealgps.access_request_system.dto.resource.UpdateResourceRequest;
import io.github.darealgps.access_request_system.service.ResourceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<ResourceResponse> getAllResources() {
        return resourceService.getAllResources();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ResourceResponse createResource(@Valid @RequestBody CreateResourceRequest request) {
        return resourceService.createResource(request);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResourceResponse updateResource(
            @PathVariable Long id,
            @Valid @RequestBody UpdateResourceRequest request
    ) {
        return resourceService.updateResource(id, request);
    }
}