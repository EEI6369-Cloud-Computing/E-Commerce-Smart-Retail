package com.smart_retail.auth_service.exception;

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

    private void assertErrorResponse(
            ResponseEntity<Map<String, Object>> response,
            HttpStatus expectedStatus,
            String expectedMessage) {

        assertNotNull(response);

        assertEquals(
                expectedStatus,
                response.getStatusCode()
        );

        Map<String, Object> body = response.getBody();

        assertNotNull(body);

        assertEquals(
                expectedStatus.value(),
                body.get("status")
        );

        assertEquals(
                expectedStatus.getReasonPhrase(),
                body.get("error")
        );

        assertEquals(
                expectedMessage,
                body.get("message")
        );

        assertNotNull(body.get("timestamp"));

        assertDoesNotThrow(
                () -> Instant.parse(
                        body.get("timestamp").toString()
                )
        );

        assertEquals(4, body.size());
    }

    // 1. Handle unauthorized access

    @Test
    void handleUnauthorizedException() {

        ApiException exception = new ApiException(
                HttpStatus.UNAUTHORIZED,
                "Please log in first"
        );

        ResponseEntity<Map<String, Object>> response =
                handler.handleApi(exception);

        assertErrorResponse(
                response,
                HttpStatus.UNAUTHORIZED,
                "Please log in first"
        );
    }

    // 2. Handle forbidden access

    @Test
    void handleForbiddenException() {

        ApiException exception = new ApiException(
                HttpStatus.FORBIDDEN,
                "Super Admin access only"
        );

        ResponseEntity<Map<String, Object>> response =
                handler.handleApi(exception);

        assertErrorResponse(
                response,
                HttpStatus.FORBIDDEN,
                "Super Admin access only"
        );
    }

    // 3. Handle resource not found

    @Test
    void handleNotFoundException() {

        ApiException exception = new ApiException(
                HttpStatus.NOT_FOUND,
                "Address not found"
        );

        ResponseEntity<Map<String, Object>> response =
                handler.handleApi(exception);

        assertErrorResponse(
                response,
                HttpStatus.NOT_FOUND,
                "Address not found"
        );
    }

    // 4. Handle duplicate registration

    @Test
    void handleConflictException() {

        ApiException exception = new ApiException(
                HttpStatus.CONFLICT,
                "This email is already registered"
        );

        ResponseEntity<Map<String, Object>> response =
                handler.handleApi(exception);

        assertErrorResponse(
                response,
                HttpStatus.CONFLICT,
                "This email is already registered"
        );
    }

    // 5. Handle service unavailable

    @Test
    void handleServiceUnavailableException() {

        ApiException exception = new ApiException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Service temporarily unavailable"
        );

        ResponseEntity<Map<String, Object>> response =
                handler.handleApi(exception);

        assertErrorResponse(
                response,
                HttpStatus.SERVICE_UNAVAILABLE,
                "Service temporarily unavailable"
        );
    }

    // 6. Handle illegal argument

    @Test
    void handleBadRequestException() {

        IllegalArgumentException exception =
                new IllegalArgumentException(
                        "You cannot change your own role"
                );

        ResponseEntity<Map<String, Object>> response =
                handler.handleBadRequest(exception);

        assertErrorResponse(
                response,
                HttpStatus.BAD_REQUEST,
                "You cannot change your own role"
        );
    }

    // 7. Handle unexpected exceptions

    @Test
    void handleUnexpectedException() {

        RuntimeException exception =
                new RuntimeException(
                        "Unexpected test error"
                );

        ResponseEntity<Map<String, Object>> response =
                handler.handleOthers(exception);

        assertErrorResponse(
                response,
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Something went wrong: Unexpected test error"
        );
    }

    // 8. Handle a single validation error

    @Test
    void handleSingleValidationError() {

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        BindingResult bindingResult =
                mock(BindingResult.class);

        FieldError fieldError = new FieldError(
                "registerRequest",
                "email",
                "must be a valid email address"
        );

        when(exception.getBindingResult())
                .thenReturn(bindingResult);

        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(fieldError));

        ResponseEntity<Map<String, Object>> response =
                handler.handleValidation(exception);

        assertErrorResponse(
                response,
                HttpStatus.BAD_REQUEST,
                "email must be a valid email address"
        );

        verify(bindingResult).getFieldErrors();
    }

    // 9. Handle multiple validation errors

    @Test
    void handleMultipleValidationErrors() {

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        BindingResult bindingResult =
                mock(BindingResult.class);

        FieldError nameError = new FieldError(
                "registerRequest",
                "fullName",
                "must not be blank"
        );

        FieldError emailError = new FieldError(
                "registerRequest",
                "email",
                "must be a valid email address"
        );

        FieldError passwordError = new FieldError(
                "registerRequest",
                "password",
                "must not be blank"
        );

        when(exception.getBindingResult())
                .thenReturn(bindingResult);

        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(
                        nameError,
                        emailError,
                        passwordError
                ));

        ResponseEntity<Map<String, Object>> response =
                handler.handleValidation(exception);

        assertErrorResponse(
                response,
                HttpStatus.BAD_REQUEST,
                "fullName must not be blank, "
                        + "email must be a valid email address, "
                        + "password must not be blank"
        );

        verify(bindingResult).getFieldErrors();
    }

    // 10. Verify the custom ApiException class

    @Test
    void apiExceptionStoresStatusAndMessage() {

        ApiException exception = new ApiException(
                HttpStatus.BAD_REQUEST,
                "Invalid request"
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatus()
        );

        assertEquals(
                "Invalid request",
                exception.getMessage()
        );

        assertInstanceOf(
                RuntimeException.class,
                exception
        );
    }
}
