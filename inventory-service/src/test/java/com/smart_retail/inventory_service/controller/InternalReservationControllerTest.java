
package com.smart_retail.inventory_service.controller;

import com.smart_retail.inventory_service.dto.Dtos.ReservationResponse;
import com.smart_retail.inventory_service.dto.Dtos.ReserveRequest;
import com.smart_retail.inventory_service.exception.ApiException;
import com.smart_retail.inventory_service.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InternalReservationControllerTest {

    private static final String INTERNAL_KEY = "test-internal-api-key";

    @Mock
    private ReservationService service;

    private InternalReservationController controller;

    @BeforeEach
    void setUp() {
        controller = new InternalReservationController(service, INTERNAL_KEY);
    }

    @Test
    void reserveWithCorrectKeyReturnsReservation() {
        ReserveRequest body = new ReserveRequest(
                1L,
                2,
                "ORDER-001"
        );

        ReservationResponse response = new ReservationResponse(
                10L,
                1L,
                "Laptop",
                "LAP-001",
                new BigDecimal("150000.00")
        );

        when(service.reserve(body)).thenReturn(response);

        ReservationResponse result = controller.reserve(INTERNAL_KEY, body);

        assertSame(response, result);
        verify(service).reserve(body);
    }

    @Test
    void reserveWithMissingKeyThrowsForbiddenException() {
        ReserveRequest body = new ReserveRequest(
                1L,
                2,
                "ORDER-001"
        );

        assertThrows(
                ApiException.class,
                () -> controller.reserve(null, body)
        );

        verifyNoInteractions(service);
    }

    @Test
    void reserveWithIncorrectKeyThrowsForbiddenException() {
        ReserveRequest body = new ReserveRequest(
                1L,
                2,
                "ORDER-001"
        );

        assertThrows(
                ApiException.class,
                () -> controller.reserve("wrong-key", body)
        );

        verifyNoInteractions(service);
    }

    @Test
    void confirmWithCorrectKeyConfirmsReservation() {
        assertDoesNotThrow(
                () -> controller.confirm(INTERNAL_KEY, 10L)
        );

        verify(service).confirm(10L);
    }

    @Test
    void releaseWithCorrectKeyReleasesReservation() {
        assertDoesNotThrow(
                () -> controller.release(INTERNAL_KEY, 10L)
        );

        verify(service).release(10L);
    }
}
