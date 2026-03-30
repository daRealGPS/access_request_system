package io.github.darealgps.access_request_system.mapper;

import io.github.darealgps.access_request_system.dto.user.UserResponse;
import io.github.darealgps.access_request_system.entity.AppUser;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(AppUser user) {
        Long managerId = user.getManager() != null ? user.getManager().getId() : null;

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isActive(),
                user.getRole().getName(),
                managerId,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}