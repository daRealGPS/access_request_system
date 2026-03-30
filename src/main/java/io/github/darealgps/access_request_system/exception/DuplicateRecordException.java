package io.github.darealgps.access_request_system.exception;

public class DuplicateRecordException extends IllegalArgumentException {

    public DuplicateRecordException(String message) {
        super(message);
    }
}