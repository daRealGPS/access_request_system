package io.github.darealgps.access_request_system;

import io.github.darealgps.access_request_system.entity.Role;
import io.github.darealgps.access_request_system.entity.RoleType;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuditLogControllerIntegrationTest extends AbstractIntegrationTest {

    @Test
    void adminCanReadAuditLogs() throws Exception {
        Role adminRole = createRole(RoleType.ADMIN);
        createUser("admin", "admin@example.com", "Password123!", adminRole, null, true);

        String adminToken = loginAndExtractToken("admin", "Password123!");

        mockMvc.perform(get("/api/audit-logs")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(greaterThan(0)));
    }

    @Test
    void employeeCannotReadAuditLogs() throws Exception {
        Role adminRole = createRole(RoleType.ADMIN);
        Role employeeRole = createRole(RoleType.EMPLOYEE);

        createUser("admin", "admin@example.com", "Password123!", adminRole, null, true);
        createUser("employee", "employee@example.com", "Password123!", employeeRole, null, true);

        String employeeToken = loginAndExtractToken("employee", "Password123!");

        mockMvc.perform(get("/api/audit-logs")
                        .header("Authorization", bearer(employeeToken)))
                .andExpect(status().isForbidden());
    }
}