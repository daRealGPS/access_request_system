package io.github.darealgps.access_request_system.service;

import io.github.darealgps.access_request_system.entity.AccessRequest;
import io.github.darealgps.access_request_system.entity.RequestStatus;
import io.github.darealgps.access_request_system.entity.Resource;
import io.github.darealgps.access_request_system.repository.AccessRequestRepository;
import io.github.darealgps.access_request_system.repository.ProvisioningEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccessExpiryServiceTest {

    @Mock
    private AccessRequestRepository accessRequestRepository;

    @Mock
    private ProvisioningEventRepository provisioningEventRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AccessExpiryService accessExpiryService;

    @Test
    void expireOverdueRequestsExpiresMatchingRequests() {
        AccessRequest accessRequest = new AccessRequest();
        accessRequest.setStatus(RequestStatus.PROVISIONED);
        accessRequest.setResource(resource());

        when(accessRequestRepository.findByStatusAndExpiryAtBefore(eq(RequestStatus.PROVISIONED), any(Instant.class)))
                .thenReturn(List.of(accessRequest));

        int expiredCount = accessExpiryService.expireOverdueRequests();

        assertThat(expiredCount).isEqualTo(1);
        assertThat(accessRequest.getStatus()).isEqualTo(RequestStatus.EXPIRED);
        verify(provisioningEventRepository).save(any());
        verify(auditService).log(any(), any(), any(), any(), any(), any(boolean.class));
    }

    @Test
    void expireOverdueRequestsReturnsZeroWhenNothingMatches() {
        when(accessRequestRepository.findByStatusAndExpiryAtBefore(eq(RequestStatus.PROVISIONED), any(Instant.class)))
                .thenReturn(List.of());

        int expiredCount = accessExpiryService.expireOverdueRequests();

        assertThat(expiredCount).isZero();
    }

    private Resource resource() {
        Resource resource = new Resource();
        resource.setName("VPN");
        resource.setDescription("vpn");
        resource.setApprovalRequired(true);
        resource.setDefaultExpiryDays(30);
        resource.setActive(true);
        return resource;
    }
}