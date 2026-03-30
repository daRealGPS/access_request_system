package io.github.darealgps.access_request_system.repository;

import io.github.darealgps.access_request_system.entity.AuditLog;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

public final class AuditLogSpecifications {

    private AuditLogSpecifications() {
    }

    public static Specification<AuditLog> hasAction(String action) {
        return (root, query, cb) ->
                action == null || action.isBlank() ? cb.conjunction() : cb.equal(root.get("action"), action.trim());
    }

    public static Specification<AuditLog> hasActorId(Long actorId) {
        return (root, query, cb) ->
                actorId == null ? cb.conjunction() : cb.equal(root.get("actor").get("id"), actorId);
    }

    public static Specification<AuditLog> hasSuccess(Boolean success) {
        return (root, query, cb) ->
                success == null ? cb.conjunction() : cb.equal(root.get("success"), success);
    }

    public static Specification<AuditLog> createdAtOnOrAfter(Instant createdFrom) {
        return (root, query, cb) ->
                createdFrom == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom);
    }

    public static Specification<AuditLog> createdAtOnOrBefore(Instant createdTo) {
        return (root, query, cb) ->
                createdTo == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("createdAt"), createdTo);
    }
}