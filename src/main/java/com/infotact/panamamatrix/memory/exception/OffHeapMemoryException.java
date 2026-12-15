package com.infotact.panamamatrix.memory.exception;

public class OffHeapMemoryException extends RuntimeException {

    public enum ErrorCode {
        ALLOCATION_FAILED,
        OUT_OF_BOUNDS,
        ARENA_CLOSED,
        INVALID_ARGUMENT
    }

    private final ErrorCode errorCode;

    public OffHeapMemoryException(ErrorCode errorCode, String message) {
        super("[" + errorCode + "] " + message);
        this.errorCode = errorCode;
    }

    public OffHeapMemoryException(ErrorCode errorCode, String message, Throwable cause) {
        super("[" + errorCode + "] " + message, cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}