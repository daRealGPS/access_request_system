package io.github.darealgps.access_request_system.repository;

import io.github.darealgps.access_request_system.entity.AccessRequest;
import io.github.darealgps.access_request_system.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.List;

public interface AccessRequestRepository extends JpaRepository<AccessRequest, Long>, JpaSpecificationExecutor<AccessRequest> {
    List<AccessRequest> findByStatusAndExpiryAtBefore(RequestStatus status, Instant cutoff);
}