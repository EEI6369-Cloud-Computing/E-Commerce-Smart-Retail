
package com.smart_retail.inventory_service.dto;

import com.smart_retail.inventory_service.dto.Dtos.*;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DtosTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void stockRequestAcceptsValidQuantity() {
        StockRequest request = new StockRequest(10);

        assertEquals(10, request.stockQuantity());
        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void stockRequestRejectsNullQuantity() {
        StockRequest request = new StockRequest(null);

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void stockRequestRejectsNegativeQuantity() {
        StockRequest request = new StockRequest(-1);

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void reserveRequestAcceptsValidData() {
        ReserveRequest request = new ReserveRequest(
                1L, 2, "ORDER-001"
        );

        assertEquals(1L, request.productId());
        assertEquals(2, request.quantity());
        assertEquals("ORDER-001", request.orderRef());
        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void reserveRequestRejectsNullProductId() {
        ReserveRequest request = new ReserveRequest(
                null, 2, "ORDER-001"
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void reserveRequestRejectsNullQuantity() {
        ReserveRequest request = new ReserveRequest(
                1L, null, "ORDER-001"
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void reserveRequestRejectsZeroQuantity() {
        ReserveRequest request = new ReserveRequest(
                1L, 0, "ORDER-001"
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void reserveRequestRejectsBlankOrderReference() {
        ReserveRequest request = new ReserveRequest(
                1L, 2, " "
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void reservationResponseStoresAllValues() {
        BigDecimal price = new BigDecimal("150000.00");

        ReservationResponse response = new ReservationResponse(
                10L, 1L, "Laptop", "LAP-001", price
        );

        assertEquals(10L, response.reservationId());
        assertEquals(1L, response.productId());
        assertEquals("Laptop", response.productName());
        assertEquals("LAP-001", response.sku());
        assertEquals(price, response.unitPrice());
    }

    @Test
    void categoryRequestAcceptsValidName() {
        CategoryRequest request = new CategoryRequest(
                "Electronics", "Electronic products"
        );

        assertEquals("Electronics", request.name());
        assertEquals("Electronic products", request.description());
        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void categoryRequestRejectsBlankName() {
        CategoryRequest request = new CategoryRequest(
                " ", "Electronic products"
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void productRequestAcceptsValidData() {
        ProductRequest request = new ProductRequest(
                "Laptop",
                "LAP-001",
                "Test laptop",
                new BigDecimal("150000.00"),
                10,
                5,
                1L
        );

        assertEquals("Laptop", request.name());
        assertEquals("LAP-001", request.sku());
        assertEquals(new BigDecimal("150000.00"), request.price());
        assertEquals(10, request.stockQuantity());
        assertEquals(5, request.lowStockThreshold());
        assertEquals(1L, request.categoryId());

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void productRequestRejectsBlankName() {
        ProductRequest request = new ProductRequest(
                "", "LAP-001", null,
                new BigDecimal("100.00"), 10, 5, null
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void productRequestRejectsBlankSku() {
        ProductRequest request = new ProductRequest(
                "Laptop", " ", null,
                new BigDecimal("100.00"), 10, 5, null
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void productRequestRejectsNullPrice() {
        ProductRequest request = new ProductRequest(
                "Laptop", "LAP-001", null,
                null, 10, 5, null
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void productRequestRejectsZeroPrice() {
        ProductRequest request = new ProductRequest(
                "Laptop", "LAP-001", null,
                BigDecimal.ZERO, 10, 5, null
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void productRequestRejectsNullStockQuantity() {
        ProductRequest request = new ProductRequest(
                "Laptop", "LAP-001", null,
                new BigDecimal("100.00"), null, 5, null
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void productRequestRejectsNegativeStockQuantity() {
        ProductRequest request = new ProductRequest(
                "Laptop", "LAP-001", null,
                new BigDecimal("100.00"), -1, 5, null
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void productRequestRejectsNegativeLowStockThreshold() {
        ProductRequest request = new ProductRequest(
                "Laptop", "LAP-001", null,
                new BigDecimal("100.00"), 10, -1, null
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void productRequestAllowsNullOptionalLowStockThreshold() {
        ProductRequest request = new ProductRequest(
                "Laptop", "LAP-001", null,
                new BigDecimal("100.00"), 10, null, null
        );

        assertTrue(validator.validate(request).isEmpty());
    }
}
