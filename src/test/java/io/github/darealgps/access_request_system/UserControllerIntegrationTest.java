package io.github.darealgps.access_request_system;

import io.github.darealgps.access_request_system.dto.user.CreateUserRequest;
import io.github.darealgps.access_request_system.entity.AppUser;
import io.github.darealgps.access_request_system.entity.Role;
import io.github.darealgps.access_request_system.entity.RoleType;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerIntegrationTest extends AbstractIntegrationTest {

    @Test
    void adminCanListUsers() throws Exception {
        Role adminRole = createRole(RoleType.ADMIN);
        Role employeeRole = createRole(RoleType.EMPLOYEE);

        createUser("admin", "admin@example.com", "Password123!", adminRole, null, true);
        createUser("employee", "employee@example.com", "Password123!", employeeRole, null, true);

        String adminToken = loginAndExtractToken("admin", "Password123!");

        mockMvc.perform(get("/api/users")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void employeeCannotListUsers() throws Exception {
        Role adminRole = createRole(RoleType.ADMIN);
        Role employeeRole = createRole(RoleType.EMPLOYEE);

        createUser("admin", "admin@example.com", "Password123!", adminRole, null, true);
        createUser("employee", "employee@example.com", "Password123!", employeeRole, null, true);

        String employeeToken = loginAndExtractToken("employee", "Password123!");

        mockMvc.perform(get("/api/users")
                        .header("Authorization", bearer(employeeToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateUser() throws Exception {
        Role adminRole = createRole(RoleType.ADMIN);
        Role managerRole = createRole(RoleType.MANAGER);
        Role employeeRole = createRole(RoleType.EMPLOYEE);

        AppUser admin = createUser("admin", "admin@example.com", "Password123!", adminRole, null, true);
        AppUser manager = createUser("manager", "manager@example.com", "Password123!", managerRole, admin, true);

        String adminToken = loginAndExtractToken("admin", "Password123!");

        CreateUserRequest request = new CreateUserRequest(
                "analyst",
                "analyst@example.com",
                "Password123!",
                RoleType.EMPLOYEE,
                manager.getId(),
                true
        );

        mockMvc.perform(post("/api/users")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("analyst"))
                .andExpect(jsonPath("$.role").value("EMPLOYEE"));
    }
}