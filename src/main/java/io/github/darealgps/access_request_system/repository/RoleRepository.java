package io.github.darealgps.access_request_system.repository;

import io.github.darealgps.access_request_system.entity.Role;
import io.github.darealgps.access_request_system.entity.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleType name);
}