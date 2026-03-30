package io.github.darealgps.access_request_system.repository;

import io.github.darealgps.access_request_system.entity.Approval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApprovalRepository extends JpaRepository<Approval, Long> {
    Optional<Approval> findByAccessRequestId(Long accessRequestId);
}