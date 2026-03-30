package io.github.darealgps.access_request_system.repository;

import io.github.darealgps.access_request_system.entity.Resource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
    boolean existsByName(String name);
}