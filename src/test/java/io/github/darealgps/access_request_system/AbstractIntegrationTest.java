package io.github.darealgps.access_request_system;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.darealgps.access_request_system.dto.auth.LoginRequest;
import io.github.darealgps.access_request_system.entity.AppUser;
import io.github.darealgps.access_request_system.entity.Resource;
import io.github.darealgps.access_request_system.entity.Role;
import io.github.darealgps.access_request_system.entity.RoleType;
import io.github.darealgps.access_request_system.repository.AccessRequestRepository;
import io.github.darealgps.access_request_system.repository.AppUserRepository;
import io.github.darealgps.access_request_system.repository.ApprovalRepository;
import io.github.darealgps.access_request_system.repository.AuditLogRepository;
import io.github.darealgps.access_request_system.repository.ProvisioningEventRepository;
import io.github.darealgps.access_request_system.repository.ResourceRepository;
import io.github.darealgps.access_request_system.repository.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
public abstract class AbstractIntegrationTest {

    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17");

    static {
        postgres.start();
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected RoleRepository roleRepository;

    @Autowired
    protected AppUserRepository appUserRepository;

    @Autowired
    protected ResourceRepository resourceRepository;

    @Autowired
    protected AccessRequestRepository accessRequestRepository;

    @Autowired
    protected ApprovalRepository approvalRepository;

    @Autowired
    protected ProvisioningEventRepository provisioningEventRepository;

    @Autowired
    protected AuditLogRepository auditLogRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @BeforeEach
    void resetDatabase() {
        provisioningEventRepository.deleteAllInBatch();
        approvalRepository.deleteAllInBatch();
        auditLogRepository.deleteAllInBatch();
        accessRequestRepository.deleteAllInBatch();
        resourceRepository.deleteAllInBatch();
        appUserRepository.deleteAllInBatch();
        roleRepository.deleteAllInBatch();
    }

    protected Role createRole(RoleType roleType) {
        Role role = new Role();
        role.setName(roleType);
        return roleRepository.save(role);
    }

    protected AppUser createUser(
            String username,
            String email,
            String rawPassword,
            Role role,
            AppUser manager,
            boolean active
    ) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setManager(manager);
        user.setActive(active);
        return appUserRepository.save(user);
    }

    protected Resource createResource(
            String name,
            String description,
            boolean approvalRequired,
            int defaultExpiryDays,
            boolean active
    ) {
        Resource resource = new Resource();
        resource.setName(name);
        resource.setDescription(description);
        resource.setApprovalRequired(approvalRequired);
        resource.setDefaultExpiryDays(defaultExpiryDays);
        resource.setActive(active);
        return resourceRepository.save(resource);
    }

    protected String loginAndExtractToken(String username, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(new LoginRequest(username, password))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode json = objectMapper.readTree(response);
        return json.get("token").asText();
    }

    protected String bearer(String token) {
        return "Bearer " + token;
    }

    protected String asJson(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    protected long extractId(String json) throws Exception {
        return objectMapper.readTree(json).get("id").asLong();
    }
}