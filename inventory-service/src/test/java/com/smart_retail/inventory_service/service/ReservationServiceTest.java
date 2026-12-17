
package com.smart_retail.inventory_service.service;

import com.smart_retail.inventory_service.dto.Dtos.ReservationResponse;
import com.smart_retail.inventory_service.dto.Dtos.ReserveRequest;
import com.smart_retail.inventory_service.exception.InsufficientStockException;
import com.smart_retail.inventory_service.exception.ResourceNotFoundException;
import com.smart_retail.inventory_service.model.Product;
import com.smart_retail.inventory_service.model.StockReservation;
import com.smart_retail.inventory_service.repository.ProductRepository;
import com.smart_retail.inventory_service.repository.StockReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ProductRepository products;

    @Mock
    private StockReservationRepository reservations;

    @InjectMocks
    private ReservationService service;

    private Product product;
    private ReserveRequest request;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setName("Wireless Mouse");
        product.setSku("MOUSE-001");
        product.setPrice(new BigDecimal("2500.00"));
        product.setStockQuantity(10);

        request = new ReserveRequest(1L, 3, "ORDER-001");
    }

    @Test
    void reserveCreatesReservationAndReducesStock() {
        when(products.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(reservations.save(any(StockReservation.class)))
                .thenAnswer(invocation -> {
                    StockReservation reservation = invocation.getArgument(0);
                    reservation.setId(100L);
                    return reservation;
                });

        ReservationResponse result = service.reserve(request);

        assertEquals(7, product.getStockQuantity());
        assertEquals(100L, result.reservationId());
        assertEquals(1L, result.productId());
        assertEquals("Wireless Mouse", result.productName());
        assertEquals("MOUSE-001", result.sku());
        assertEquals(new BigDecimal("2500.00"), result.unitPrice());

        verify(products).findByIdForUpdate(1L);
        verify(reservations).save(any(StockReservation.class));
    }

    @Test
    void reserveThrowsExceptionWhenProductDoesNotExist() {
        when(products.findByIdForUpdate(99L))
                .thenReturn(Optional.empty());

        ReserveRequest missingProductRequest =
                new ReserveRequest(99L, 2, "ORDER-002");

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.reserve(missingProductRequest)
        );

        verify(reservations, never()).save(any(StockReservation.class));
    }

    @Test
    void reserveThrowsExceptionWhenStockIsInsufficient() {
        product.setStockQuantity(2);

        when(products.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        InsufficientStockException exception = assertThrows(
                InsufficientStockException.class,
                () -> service.reserve(request)
        );

        assertEquals("Only 2 left for Wireless Mouse", exception.getMessage());
        assertEquals(2, product.getStockQuantity());

        verify(reservations, never()).save(any(StockReservation.class));
    }

    @Test
    void confirmChangesReservedStatusToConfirmed() {
        StockReservation reservation = new StockReservation();
        reservation.setId(100L);
        reservation.setStatus("RESERVED");

        when(reservations.findById(100L))
                .thenReturn(Optional.of(reservation));

        service.confirm(100L);

        assertEquals("CONFIRMED", reservation.getStatus());
    }

    @Test
    void confirmDoesNotChangeAlreadyConfirmedStatus() {
        StockReservation reservation = new StockReservation();
        reservation.setId(100L);
        reservation.setStatus("CONFIRMED");

        when(reservations.findById(100L))
                .thenReturn(Optional.of(reservation));

        service.confirm(100L);

        assertEquals("CONFIRMED", reservation.getStatus());
    }

    @Test
    void confirmDoesNotChangeReleasedStatus() {
        StockReservation reservation = new StockReservation();
        reservation.setId(100L);
        reservation.setStatus("RELEASED");

        when(reservations.findById(100L))
                .thenReturn(Optional.of(reservation));

        service.confirm(100L);

        assertEquals("RELEASED", reservation.getStatus());
    }

    @Test
    void confirmThrowsExceptionWhenReservationDoesNotExist() {
        when(reservations.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.confirm(99L)
        );
    }

    @Test
    void releaseRestoresStockAndChangesStatus() {
        StockReservation reservation = new StockReservation();
        reservation.setId(100L);
        reservation.setProductId(1L);
        reservation.setQuantity(3);
        reservation.setStatus("RESERVED");

        product.setStockQuantity(7);

        when(reservations.findById(100L))
                .thenReturn(Optional.of(reservation));

        when(products.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        service.release(100L);

        assertEquals(10, product.getStockQuantity());
        assertEquals("RELEASED", reservation.getStatus());

        verify(products).findByIdForUpdate(1L);
    }

    @Test
    void releaseChangesStatusWhenProductDoesNotExist() {
        StockReservation reservation = new StockReservation();
        reservation.setId(100L);
        reservation.setProductId(99L);
        reservation.setQuantity(3);
        reservation.setStatus("RESERVED");

        when(reservations.findById(100L))
                .thenReturn(Optional.of(reservation));

        when(products.findByIdForUpdate(99L))
                .thenReturn(Optional.empty());

        service.release(100L);

        assertEquals("RELEASED", reservation.getStatus());
        verify(products).findByIdForUpdate(99L);
    }

    @Test
    void releaseDoesNothingWhenReservationIsConfirmed() {
        StockReservation reservation = new StockReservation();
        reservation.setId(100L);
        reservation.setProductId(1L);
        reservation.setQuantity(3);
        reservation.setStatus("CONFIRMED");

        when(reservations.findById(100L))
                .thenReturn(Optional.of(reservation));

        service.release(100L);

        assertEquals("CONFIRMED", reservation.getStatus());
        verify(products, never()).findByIdForUpdate(anyLong());
    }

    @Test
    void releaseDoesNothingWhenReservationIsAlreadyReleased() {
        StockReservation reservation = new StockReservation();
        reservation.setId(100L);
        reservation.setProductId(1L);
        reservation.setQuantity(3);
        reservation.setStatus("RELEASED");

        when(reservations.findById(100L))
                .thenReturn(Optional.of(reservation));

        service.release(100L);

        assertEquals("RELEASED", reservation.getStatus());
        verify(products, never()).findByIdForUpdate(anyLong());
    }

    @Test
    void releaseThrowsExceptionWhenReservationDoesNotExist() {
        when(reservations.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.release(99L)
        );

        verify(products, never()).findByIdForUpdate(anyLong());
    }
}
