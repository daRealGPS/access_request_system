package io.github.darealgps.access_request_system.service;

import io.github.darealgps.access_request_system.dto.auth.AuthResponse;
import io.github.darealgps.access_request_system.dto.auth.LoginRequest;
import io.github.darealgps.access_request_system.entity.AppUser;
import io.github.darealgps.access_request_system.repository.AppUserRepository;
import io.github.darealgps.access_request_system.security.JwtService;
import io.github.darealgps.access_request_system.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AppUserRepository appUserRepository;
    private final AuditService auditService;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            AppUserRepository appUserRepository,
            AuditService auditService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.appUserRepository = appUserRepository;
        this.auditService = auditService;
    }

    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );

            UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

            AppUser actor = appUserRepository.findById(principal.getId()).orElse(null);

            auditService.log(
                    actor,
                    "LOGIN_SUCCESS",
                    "APP_USER",
                    principal.getId(),
                    "Successful login",
                    true
            );

            String token = jwtService.generateToken(principal);

            return new AuthResponse(
                    token,
                    principal.getId(),
                    principal.getUsername(),
                    principal.getRole()
            );
        } catch (AuthenticationException ex) {
            AppUser actor = appUserRepository.findByUsername(request.username()).orElse(null);

            auditService.log(
                    actor,
                    "LOGIN_FAILURE",
                    "APP_USER",
                    actor != null ? actor.getId() : null,
                    "Failed login attempt for username=" + request.username(),
                    false
            );

            throw ex;
        }
    }
}