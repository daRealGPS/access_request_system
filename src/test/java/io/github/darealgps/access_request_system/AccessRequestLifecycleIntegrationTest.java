package io.github.darealgps.access_request_system;

import io.github.darealgps.access_request_system.dto.request.ApproveAccessRequestRequest;
import io.github.darealgps.access_request_system.dto.request.CreateAccessRequestRequest;
import io.github.darealgps.access_request_system.dto.request.ProvisionAccessRequestRequest;
import io.github.darealgps.access_request_system.dto.request.RevokeAccessRequestRequest;
import io.github.darealgps.access_request_system.entity.AppUser;
import io.github.darealgps.access_request_system.entity.Resource;
import io.github.darealgps.access_request_system.entity.Role;
import io.github.darealgps.access_request_system.entity.RoleType;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AccessRequestLifecycleIntegrationTest extends AbstractIntegrationTest {

    @Test
    void fullLifecycleWorks() throws Exception {
        Role adminRole = createRole(RoleType.ADMIN);
        Role managerRole = createRole(RoleType.MANAGER);
        Role employeeRole = createRole(RoleType.EMPLOYEE);

        AppUser admin = createUser("admin", "admin@example.com", "Password123!", adminRole, null, true);
        AppUser manager = createUser("manager", "manager@example.com", "Password123!", managerRole, admin, true);
        createUser("employee", "employee@example.com", "Password123!", employeeRole, manager, true);

        Resource resource = createResource("VPN", "Company VPN", true, 30, true);

        String adminToken = loginAndExtractToken("admin", "Password123!");
        String managerToken = loginAndExtractToken("manager", "Password123!");
        String employeeToken = loginAndExtractToken("employee", "Password123!");

        String createResponse = mockMvc.perform(post("/api/requests")
                        .header("Authorization", bearer(employeeToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(new CreateAccessRequestRequest(resource.getId(), "Need VPN access"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long requestId = extractId(createResponse);

        mockMvc.perform(patch("/api/requests/{id}/approve", requestId)
                        .header("Authorization", bearer(managerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(new ApproveAccessRequestRequest("Looks valid"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(patch("/api/requests/{id}/provision", requestId)
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(new ProvisionAccessRequestRequest("Granted in target system"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PROVISIONED"))
                .andExpect(jsonPath("$.expiryAt").isNotEmpty());

        mockMvc.perform(patch("/api/requests/{id}/revoke", requestId)
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(new RevokeAccessRequestRequest("No longer needed"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REVOKED"))
                .andExpect(jsonPath("$.revokedAt").isNotEmpty());
    }

    @Test
    void employeeOnlySeesOwnRequests() throws Exception {
        Role adminRole = createRole(RoleType.ADMIN);
        Role managerRole = createRole(RoleType.MANAGER);
        Role employeeRole = createRole(RoleType.EMPLOYEE);

        AppUser admin = createUser("admin", "admin@example.com", "Password123!", adminRole, null, true);
        AppUser manager = createUser("manager", "manager@example.com", "Password123!", managerRole, admin, true);
        createUser("employee1", "employee1@example.com", "Password123!", employeeRole, manager, true);
        createUser("employee2", "employee2@example.com", "Password123!", employeeRole, manager, true);

        Resource resource = createResource("VPN", "Company VPN", true, 30, true);

        String employee1Token = loginAndExtractToken("employee1", "Password123!");
        String employee2Token = loginAndExtractToken("employee2", "Password123!");

        mockMvc.perform(post("/api/requests")
                        .header("Authorization", bearer(employee1Token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(new CreateAccessRequestRequest(resource.getId(), "Need VPN 1"))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/requests")
                        .header("Authorization", bearer(employee2Token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(new CreateAccessRequestRequest(resource.getId(), "Need VPN 2"))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/requests")
                        .header("Authorization", bearer(employee1Token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].requestorUsername").value("employee1"));
    }

    @Test
    void managerOnlySeesDirectReportsAndSelf() throws Exception {
        Role adminRole = createRole(RoleType.ADMIN);
        Role managerRole = createRole(RoleType.MANAGER);
        Role employeeRole = createRole(RoleType.EMPLOYEE);

        AppUser admin = createUser("admin", "admin@example.com", "Password123!", adminRole, null, true);
        AppUser manager1 = createUser("manager1", "manager1@example.com", "Password123!", managerRole, admin, true);
        AppUser manager2 = createUser("manager2", "manager2@example.com", "Password123!", managerRole, admin, true);
        createUser("employee1", "employee1@example.com", "Password123!", employeeRole, manager1, true);
        createUser("employee2", "employee2@example.com", "Password123!", employeeRole, manager2, true);

        Resource resource = createResource("VPN", "Company VPN", true, 30, true);

        String employee1Token = loginAndExtractToken("employee1", "Password123!");
        String employee2Token = loginAndExtractToken("employee2", "Password123!");
        String manager1Token = loginAndExtractToken("manager1", "Password123!");

        mockMvc.perform(post("/api/requests")
                        .header("Authorization", bearer(employee1Token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(new CreateAccessRequestRequest(resource.getId(), "Need VPN 1"))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/requests")
                        .header("Authorization", bearer(employee2Token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(new CreateAccessRequestRequest(resource.getId(), "Need VPN 2"))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/requests")
                        .header("Authorization", bearer(manager1Token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].requestorUsername").value("employee1"));
    }
}