
package com.smart_retail.inventory_service.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleApiReturnsCorrectResponse() {
        ApiException exception = new ApiException(
                HttpStatus.FORBIDDEN,
                "Access denied"
        );

        ResponseEntity<Map<String, Object>> response =
                handler.handleApi(exception);

        assertEquals(403, response.getStatusCode().value());
        assertEquals("Access denied", response.getBody().get("message"));
        assertEquals("Forbidden", response.getBody().get("error"));
        assertEquals(403, response.getBody().get("status"));
        assertNotNull(response.getBody().get("timestamp"));
    }

    @Test
    void handleNotFoundReturnsCorrectResponse() {
        ResourceNotFoundException exception =
                new ResourceNotFoundException("Product not found");

        ResponseEntity<Map<String, Object>> response =
                handler.handleNotFound(exception);

        assertEquals(404, response.getStatusCode().value());
        assertEquals("Product not found", response.getBody().get("message"));
        assertEquals("Not Found", response.getBody().get("error"));
    }

    @Test
    void handleConflictReturnsCorrectResponse() {
        InsufficientStockException exception =
                new InsufficientStockException("Insufficient stock");

        ResponseEntity<Map<String, Object>> response =
                handler.handleConflict(exception);

        assertEquals(409, response.getStatusCode().value());
        assertEquals("Insufficient stock", response.getBody().get("message"));
        assertEquals("Conflict", response.getBody().get("error"));
    }

    @Test
    void handleValidationReturnsFieldErrors() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "request");

        bindingResult.addError(
                new FieldError("request", "name", "must not be blank")
        );

        bindingResult.addError(
                new FieldError("request", "price", "must be positive")
        );

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<Map<String, Object>> response =
                handler.handleValidation(exception);

        assertEquals(400, response.getStatusCode().value());
        assertEquals(
                "name must not be blank, price must be positive",
                response.getBody().get("message")
        );
        assertEquals("Bad Request", response.getBody().get("error"));
    }

    @Test
    void handleValidationWithNoFieldErrorsReturnsEmptyMessage() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "request");

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<Map<String, Object>> response =
                handler.handleValidation(exception);

        assertEquals(400, response.getStatusCode().value());
        assertEquals("", response.getBody().get("message"));
    }

    @Test
    void handleBadRequestReturnsCorrectResponse() {
        IllegalArgumentException exception =
                new IllegalArgumentException("Duplicate SKU");

        ResponseEntity<Map<String, Object>> response =
                handler.handleBadRequest(exception);

        assertEquals(400, response.getStatusCode().value());
        assertEquals("Duplicate SKU", response.getBody().get("message"));
        assertEquals("Bad Request", response.getBody().get("error"));
    }

    @Test
    void handleOthersReturnsInternalServerError() {
        Exception exception = new Exception("Database unavailable");

        ResponseEntity<Map<String, Object>> response =
                handler.handleOthers(exception);

        assertEquals(500, response.getStatusCode().value());
        assertEquals(
                "Something went wrong: Database unavailable",
                response.getBody().get("message")
        );
        assertEquals("Internal Server Error", response.getBody().get("error"));
    }
}
