package io.github.darealgps.access_request_system.repository;

import io.github.darealgps.access_request_system.entity.ProvisioningEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProvisioningEventRepository extends JpaRepository<ProvisioningEvent, Long> {
    List<ProvisioningEvent> findByAccessRequestIdOrderByEventAtAsc(Long accessRequestId);
}