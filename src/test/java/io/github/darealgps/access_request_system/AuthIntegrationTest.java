package io.github.darealgps.access_request_system;

import io.github.darealgps.access_request_system.dto.auth.LoginRequest;
import io.github.darealgps.access_request_system.entity.Role;
import io.github.darealgps.access_request_system.entity.RoleType;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthIntegrationTest extends AbstractIntegrationTest {

    @Test
    void loginReturnsTokenForValidCredentials() throws Exception {
        Role adminRole = createRole(RoleType.ADMIN);
        createUser("admin", "admin@example.com", "Password123!", adminRole, null, true);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(new LoginRequest("admin", "Password123!"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void loginFailsForWrongPassword() throws Exception {
        Role adminRole = createRole(RoleType.ADMIN);
        createUser("admin", "admin@example.com", "Password123!", adminRole, null, true);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(new LoginRequest("admin", "WrongPassword123!"))))
                .andExpect(status().isUnauthorized());
    }
}