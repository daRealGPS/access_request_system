package io.github.darealgps.access_request_system.controller;

import io.github.darealgps.access_request_system.dto.auth.AuthResponse;
import io.github.darealgps.access_request_system.dto.auth.LoginRequest;
import io.github.darealgps.access_request_system.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}