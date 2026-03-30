package io.github.darealgps.access_request_system.service;

import io.github.darealgps.access_request_system.dto.request.AccessRequestResponse;
import io.github.darealgps.access_request_system.dto.request.ApproveAccessRequestRequest;
import io.github.darealgps.access_request_system.dto.request.ProvisionAccessRequestRequest;
import io.github.darealgps.access_request_system.dto.request.RevokeAccessRequestRequest;
import io.github.darealgps.access_request_system.entity.AccessRequest;
import io.github.darealgps.access_request_system.entity.AppUser;
import io.github.darealgps.access_request_system.entity.RequestStatus;
import io.github.darealgps.access_request_system.entity.Resource;
import io.github.darealgps.access_request_system.entity.Role;
import io.github.darealgps.access_request_system.entity.RoleType;
import io.github.darealgps.access_request_system.exception.InvalidStateTransitionException;
import io.github.darealgps.access_request_system.mapper.AccessRequestMapper;
import io.github.darealgps.access_request_system.repository.AccessRequestRepository;
import io.github.darealgps.access_request_system.repository.AppUserRepository;
import io.github.darealgps.access_request_system.repository.ApprovalRepository;
import io.github.darealgps.access_request_system.repository.ProvisioningEventRepository;
import io.github.darealgps.access_request_system.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccessRequestActionServiceTest {

    @Mock
    private AccessRequestRepository accessRequestRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private ApprovalRepository approvalRepository;

    @Mock
    private ProvisioningEventRepository provisioningEventRepository;

    @Mock
    private AccessRequestMapper accessRequestMapper;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AccessRequestActionService accessRequestActionService;

    @Test
    void approveRequestRejectsNonSubmittedStatus() {
        AppUser admin = user(1L, RoleType.ADMIN, null);
        AccessRequest accessRequest = request(10L, RequestStatus.APPROVED, user(3L, RoleType.EMPLOYEE, admin), resource(30));

        when(accessRequestRepository.findById(10L)).thenReturn(java.util.Optional.of(accessRequest));
        when(appUserRepository.findById(1L)).thenReturn(java.util.Optional.of(admin));

        assertThatThrownBy(() -> accessRequestActionService.approveRequest(
                principal(1L, RoleType.ADMIN),
                10L,
                new ApproveAccessRequestRequest("ok")
        )).isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void approveRequestRejectsEmployeeActor() {
        AppUser employee = user(3L, RoleType.EMPLOYEE, null);
        AccessRequest accessRequest = request(10L, RequestStatus.SUBMITTED, employee, resource(30));

        when(accessRequestRepository.findById(10L)).thenReturn(java.util.Optional.of(accessRequest));
        when(appUserRepository.findById(3L)).thenReturn(java.util.Optional.of(employee));

        assertThatThrownBy(() -> accessRequestActionService.approveRequest(
                principal(3L, RoleType.EMPLOYEE),
                10L,
                new ApproveAccessRequestRequest("ok")
        )).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void approveRequestRejectsManagerWhoIsNotDirectManager() {
        AppUser actualManager = user(2L, RoleType.MANAGER, null);
        AppUser otherManager = user(5L, RoleType.MANAGER, null);
        AppUser employee = user(3L, RoleType.EMPLOYEE, actualManager);
        AccessRequest accessRequest = request(10L, RequestStatus.SUBMITTED, employee, resource(30));

        when(accessRequestRepository.findById(10L)).thenReturn(java.util.Optional.of(accessRequest));
        when(appUserRepository.findById(5L)).thenReturn(java.util.Optional.of(otherManager));

        assertThatThrownBy(() -> accessRequestActionService.approveRequest(
                principal(5L, RoleType.MANAGER),
                10L,
                new ApproveAccessRequestRequest("ok")
        )).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void provisionRequestSetsProvisionedStatusAndExpiry() {
        AppUser admin = user(1L, RoleType.ADMIN, null);
        AccessRequest accessRequest = request(10L, RequestStatus.APPROVED, user(3L, RoleType.EMPLOYEE, admin), resource(30));

        when(accessRequestRepository.findById(10L)).thenReturn(java.util.Optional.of(accessRequest));
        when(appUserRepository.findById(1L)).thenReturn(java.util.Optional.of(admin));
        when(accessRequestMapper.toResponse(any())).thenAnswer(invocation -> {
            AccessRequest ar = invocation.getArgument(0);
            return new AccessRequestResponse(
                    ar.getId(),
                    null,
                    null,
                    null,
                    null,
                    ar.getJustification(),
                    ar.getStatus(),
                    ar.getSubmittedAt(),
                    ar.getDecidedAt(),
                    ar.getProvisionedAt(),
                    ar.getRevokedAt(),
                    ar.getExpiryAt(),
                    ar.getLastModifiedAt()
            );
        });

        AccessRequestResponse response = accessRequestActionService.provisionRequest(
                principal(1L, RoleType.ADMIN),
                10L,
                new ProvisionAccessRequestRequest("granted")
        );

        assertThat(response.status()).isEqualTo(RequestStatus.PROVISIONED);
        assertThat(accessRequest.getProvisionedAt()).isNotNull();
        assertThat(accessRequest.getExpiryAt()).isNotNull();
        verify(provisioningEventRepository).save(any());
    }

    @Test
    void revokeRequestRequiresProvisionedStatus() {
        AppUser admin = user(1L, RoleType.ADMIN, null);
        AccessRequest accessRequest = request(10L, RequestStatus.APPROVED, user(3L, RoleType.EMPLOYEE, admin), resource(30));

        when(accessRequestRepository.findById(10L)).thenReturn(java.util.Optional.of(accessRequest));
        when(appUserRepository.findById(1L)).thenReturn(java.util.Optional.of(admin));

        assertThatThrownBy(() -> accessRequestActionService.revokeRequest(
                principal(1L, RoleType.ADMIN),
                10L,
                new RevokeAccessRequestRequest("remove")
        )).isInstanceOf(InvalidStateTransitionException.class);
    }

    private UserPrincipal principal(Long id, RoleType roleType) {
        return new UserPrincipal(id, "user" + id, "password", roleType, true);
    }

    private AppUser user(Long id, RoleType roleType, AppUser manager) {
        Role role = new Role();
        role.setName(roleType);

        AppUser user = new AppUser();

        try {
            java.lang.reflect.Field idField = AppUser.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(user, id);
        } catch (Exception ignored) {
        }

        user.setUsername("user" + id);
        user.setEmail("user" + id + "@example.com");
        user.setPasswordHash("hash");
        user.setRole(role);
        user.setManager(manager);
        user.setActive(true);
        return user;
    }

    private Resource resource(int defaultExpiryDays) {
        Resource resource = new Resource();
        resource.setName("VPN");
        resource.setDescription("vpn");
        resource.setApprovalRequired(true);
        resource.setDefaultExpiryDays(defaultExpiryDays);
        resource.setActive(true);
        return resource;
    }

    private AccessRequest request(Long id, RequestStatus status, AppUser requestor, Resource resource) {
        AccessRequest accessRequest = new AccessRequest();

        try {
            java.lang.reflect.Field idField = AccessRequest.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(accessRequest, id);
        } catch (Exception ignored) {
        }

        accessRequest.setRequestor(requestor);
        accessRequest.setResource(resource);
        accessRequest.setJustification("Need access");
        accessRequest.setStatus(status);
        accessRequest.setDecidedAt(Instant.now());
        return accessRequest;
    }
}