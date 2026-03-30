package io.github.darealgps.access_request_system.exception;

public class InvalidStateTransitionException extends IllegalArgumentException {

    public InvalidStateTransitionException(String message) {
        super(message);
    }
}