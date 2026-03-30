package io.github.darealgps.access_request_system.exception;

import java.time.Instant;
import java.util.List;

public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String path,
        List<String> details
) {
}