package io.github.darealgps.access_request_system.repository;

import io.github.darealgps.access_request_system.entity.AccessRequest;
import io.github.darealgps.access_request_system.entity.RequestStatus;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

public final class AccessRequestSpecifications {

    private AccessRequestSpecifications() {
    }

    public static Specification<AccessRequest> hasStatus(RequestStatus status) {
        return (root, query, cb) ->
                status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<AccessRequest> hasRequestorId(Long requestorId) {
        return (root, query, cb) ->
                requestorId == null ? cb.conjunction() : cb.equal(root.get("requestor").get("id"), requestorId);
    }

    public static Specification<AccessRequest> hasResourceId(Long resourceId) {
        return (root, query, cb) ->
                resourceId == null ? cb.conjunction() : cb.equal(root.get("resource").get("id"), resourceId);
    }

    public static Specification<AccessRequest> submittedAtOnOrAfter(Instant submittedFrom) {
        return (root, query, cb) ->
                submittedFrom == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("submittedAt"), submittedFrom);
    }

    public static Specification<AccessRequest> submittedAtOnOrBefore(Instant submittedTo) {
        return (root, query, cb) ->
                submittedTo == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("submittedAt"), submittedTo);
    }

    public static Specification<AccessRequest> visibleToManager(Long managerId) {
        return (root, query, cb) -> cb.or(
                cb.equal(root.get("requestor").get("id"), managerId),
                cb.equal(root.get("requestor").get("manager").get("id"), managerId)
        );
    }
}