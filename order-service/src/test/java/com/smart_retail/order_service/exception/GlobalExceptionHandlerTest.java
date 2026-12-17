package com.smart_retail.order_service.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    // Helper method to verify error responses

    private void assertErrorResponse(
            ResponseEntity<Map<String, Object>> response,
            HttpStatus expectedStatus,
            String expectedMessage) {

        assertEquals(expectedStatus,
                response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(expectedStatus.value(),
                response.getBody().get("status"));

        assertEquals(expectedStatus.getReasonPhrase(),
                response.getBody().get("error"));

        assertEquals(expectedMessage,
                response.getBody().get("message"));

        assertNotNull(response.getBody().get("timestamp"));

        assertDoesNotThrow(() -> Instant.parse(
                response.getBody().get("timestamp").toString()));
    }

    // Test 1: Handle unauthorized access

    @Test
    void handleApiReturnsUnauthorized() {

        ApiException exception = new ApiException(
                HttpStatus.UNAUTHORIZED,
                "Please log in first");

        assertErrorResponse(
                handler.handleApi(exception),
                HttpStatus.UNAUTHORIZED,
                "Please log in first"
        );
    }

    // Test 2: Handle forbidden access

    @Test
    void handleApiReturnsForbidden() {

        ApiException exception = new ApiException(
                HttpStatus.FORBIDDEN,
                "Access denied");

        assertErrorResponse(
                handler.handleApi(exception),
                HttpStatus.FORBIDDEN,
                "Access denied"
        );
    }

    // Test 3: Handle missing resources

    @Test
    void handleNotFoundReturns404() {

        ResourceNotFoundException exception =
                new ResourceNotFoundException(
                        "Order not found");

        assertErrorResponse(
                handler.handleNotFound(exception),
                HttpStatus.NOT_FOUND,
                "Order not found"
        );
    }

    // Test 4: Handle insufficient stock

    @Test
    void handleConflictReturns409() {

        InsufficientStockException exception =
                new InsufficientStockException(
                        "Insufficient stock");

        assertErrorResponse(
                handler.handleConflict(exception),
                HttpStatus.CONFLICT,
                "Insufficient stock"
        );
    }

    // Test 5: Handle unavailable inventory service

    @Test
    void handleUnavailableReturns503() {

        ServiceUnavailableException exception =
                new ServiceUnavailableException(
                        "Inventory service unavailable");

        assertErrorResponse(
                handler.handleUnavailable(exception),
                HttpStatus.SERVICE_UNAVAILABLE,
                "Inventory service unavailable"
        );
    }

    // Test 6: Handle invalid input

    @Test
    void handleBadRequestReturns400() {

        IllegalArgumentException exception =
                new IllegalArgumentException(
                        "Your cart is empty");

        assertErrorResponse(
                handler.handleBadRequest(exception),
                HttpStatus.BAD_REQUEST,
                "Your cart is empty"
        );
    }

    // Test 7: Handle unexpected server errors

    @Test
    void handleOthersReturns500() {

        Exception exception =
                new RuntimeException("Database error");

        assertErrorResponse(
                handler.handleOthers(exception),
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Something went wrong: Database error"
        );
    }

    // Test 8: Handle a single validation error

    @Test
    void handleValidationReturns400() {

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        BindingResult bindingResult =
                mock(BindingResult.class);

        when(exception.getBindingResult())
                .thenReturn(bindingResult);

        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(
                        new FieldError(
                                "request",
                                "quantity",
                                "must be greater than zero")
                ));

        assertErrorResponse(
                handler.handleValidation(exception),
                HttpStatus.BAD_REQUEST,
                "quantity must be greater than zero"
        );
    }

    // Test 9: Handle multiple validation errors

    @Test
    void handleValidationReturnsMultipleErrors() {

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        BindingResult bindingResult =
                mock(BindingResult.class);

        when(exception.getBindingResult())
                .thenReturn(bindingResult);

        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(
                        new FieldError(
                                "request",
                                "productId",
                                "must not be null"),

                        new FieldError(
                                "request",
                                "quantity",
                                "must be greater than zero")
                ));

        assertErrorResponse(
                handler.handleValidation(exception),
                HttpStatus.BAD_REQUEST,
                "productId must not be null, "
                        + "quantity must be greater than zero"
        );
    }

    // Test 10: Verify custom API exception properties

    @Test
    void apiExceptionStoresStatusAndMessage() {

        ApiException exception = new ApiException(
                HttpStatus.BAD_REQUEST,
                "Invalid request");

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatus());

        assertEquals("Invalid request",
                exception.getMessage());
    }
}
