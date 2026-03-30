package io.github.darealgps.access_request_system.controller;

import io.github.darealgps.access_request_system.dto.user.CreateUserRequest;
import io.github.darealgps.access_request_system.dto.user.UpdateUserManagerRequest;
import io.github.darealgps.access_request_system.dto.user.UpdateUserStatusRequest;
import io.github.darealgps.access_request_system.dto.user.UserResponse;
import io.github.darealgps.access_request_system.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @PatchMapping("/{id}/status")
    public UserResponse updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request
    ) {
        return userService.updateUserStatus(id, request);
    }

    @PatchMapping("/{id}/manager")
    public UserResponse updateUserManager(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserManagerRequest request
    ) {
        return userService.updateUserManager(id, request);
    }
}