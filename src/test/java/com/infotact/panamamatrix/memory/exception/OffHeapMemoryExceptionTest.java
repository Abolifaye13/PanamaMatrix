package com.infotact.panamamatrix.memory.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OffHeapMemoryExceptionTest {

    @Test
    void shouldStoreCorrectErrorCode() {
        OffHeapMemoryException exception =
                new OffHeapMemoryException(
                        OffHeapMemoryException.ErrorCode.ALLOCATION_FAILED,
                        "Memory allocation failed"
                );

        assertEquals(
                OffHeapMemoryException.ErrorCode.ALLOCATION_FAILED,
                exception.getErrorCode()
        );
    }

    @Test
    void shouldIncludeErrorCodeInMessage() {
        OffHeapMemoryException exception =
                new OffHeapMemoryException(
                        OffHeapMemoryException.ErrorCode.OUT_OF_BOUNDS,
                        "Invalid memory access"
                );

        assertEquals(
                "[OUT_OF_BOUNDS] Invalid memory access",
                exception.getMessage()
        );
    }

    @Test
    void shouldPreserveOriginalCause() {
        RuntimeException cause = new RuntimeException("Original cause");

        OffHeapMemoryException exception =
                new OffHeapMemoryException(
                        OffHeapMemoryException.ErrorCode.ARENA_CLOSED,
                        "Memory arena is closed",
                        cause
                );

        assertSame(cause, exception.getCause());
    }

    @Test
    void shouldSupportAllErrorCodes() {
        for (OffHeapMemoryException.ErrorCode code :
                OffHeapMemoryException.ErrorCode.values()) {

            OffHeapMemoryException exception =
                    new OffHeapMemoryException(code, "Test error");

            assertEquals(code, exception.getErrorCode());
            assertTrue(exception.getMessage().contains(code.name()));
        }
    }
}
