
package com.smart_retail.inventory_service.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

class ApiExceptionTest {

    @Test
    void constructorStoresStatusAndMessage() {
        ApiException exception = new ApiException(
                HttpStatus.FORBIDDEN,
                "Access denied"
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        assertEquals("Access denied", exception.getMessage());
    }

    @Test
    void exceptionIsRuntimeException() {
        ApiException exception = new ApiException(
                HttpStatus.BAD_REQUEST,
                "Invalid request"
        );

        assertInstanceOf(RuntimeException.class, exception);
    }
}
