
package com.smart_retail.order_service.service;

import com.smart_retail.order_service.client.InventoryClient;
import com.smart_retail.order_service.dto.Dtos.ReservationResponse;
import com.smart_retail.order_service.exception.ApiException;
import com.smart_retail.order_service.exception.ResourceNotFoundException;
import com.smart_retail.order_service.model.CartItem;
import com.smart_retail.order_service.model.Order;
import com.smart_retail.order_service.repository.CartItemRepository;
import com.smart_retail.order_service.repository.OrderRepository;
import com.smart_retail.order_service.security.AuthUser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.support.TransactionCallback;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orders;

    @Mock
    private CartItemRepository carts;

    @Mock
    private InventoryClient inventory;

    @Mock
    private TransactionTemplate tx;

    @InjectMocks
    private OrderService service;

    private AuthUser user;
    private Order order;
    private CartItem item;
    private ReservationResponse reservation;

    @BeforeEach
    void setUp() {

        user = new AuthUser(
                1L, "customer@example.com", "CUSTOMER");

        order = new Order();
        order.setId(1L);
        order.setUserId(1L);
        order.setStatus("CONFIRMED");

        item = new CartItem();
        item.setProductId(10L);
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("90.00"));

        reservation = new ReservationResponse(
                100L,
                10L,
                "Laptop",
                "LAP-001",
                new BigDecimal("100.00")
        );
    }

    private void mockTransaction() {

        when(tx.execute(any())).thenAnswer(invocation -> {

            TransactionCallback<?> callback =
                    invocation.getArgument(0);

            return callback.doInTransaction(null);
        });
    }

    // Test 1: Successful checkout

    @Test
    void checkoutSuccessfullyCreatesOrder() {

        when(carts.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of(item));

        when(inventory.reserve(eq(10L), eq(2), anyString()))
                .thenReturn(reservation);

        mockTransaction();

        when(orders.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order result = service.checkout(user, "Kandy");

        assertEquals(1L, result.getUserId());
        assertEquals("customer@example.com",
                result.getCustomerEmail());
        assertEquals("Kandy", result.getShippingAddress());
        assertEquals("CONFIRMED", result.getStatus());

        assertEquals(new BigDecimal("200.00"),
                result.getTotalPrice());

        assertEquals(1, result.getItems().size());

        assertEquals(new BigDecimal("100.00"),
                result.getItems().get(0).getUnitPrice());

        assertEquals(2,
                result.getItems().get(0).getQuantity());

        verify(orders).save(any(Order.class));
        verify(carts).deleteAll(List.of(item));
        verify(inventory).confirm(100L);
    }

    // Test 2: Checkout with an empty cart

    @Test
    void checkoutRejectsEmptyCart() {

        when(carts.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.checkout(user, "Kandy")
        );

        assertEquals("Your cart is empty",
                exception.getMessage());

        verifyNoInteractions(inventory, orders, tx);
    }

    // Test 3: Stock reservation failure

    @Test
    void checkoutReleasesEarlierReservationWhenNextFails() {

        CartItem secondItem = new CartItem();
        secondItem.setProductId(20L);
        secondItem.setQuantity(1);

        when(carts.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of(item, secondItem));

        when(inventory.reserve(eq(10L), eq(2), anyString()))
                .thenReturn(reservation);

        when(inventory.reserve(eq(20L), eq(1), anyString()))
                .thenThrow(new RuntimeException("Insufficient stock"));

        assertThrows(
                RuntimeException.class,
                () -> service.checkout(user, "Kandy")
        );

        verify(inventory).release(100L);
        verify(inventory, never()).confirm(anyLong());
        verifyNoInteractions(orders, tx);
    }

    // Test 4: Database failure during checkout

    @Test
    void checkoutReleasesReservationWhenSavingFails() {

        when(carts.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of(item));

        when(inventory.reserve(eq(10L), eq(2), anyString()))
                .thenReturn(reservation);

        mockTransaction();

        when(orders.save(any(Order.class)))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(
                RuntimeException.class,
                () -> service.checkout(user, "Kandy")
        );

        verify(inventory).release(100L);
        verify(inventory, never()).confirm(anyLong());
        verify(carts, never()).deleteAll(anyList());
    }

    // Test 5: Reservation confirmation failure

    @Test
    void checkoutReturnsSavedOrderWhenConfirmationFails() {

        when(carts.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of(item));

        when(inventory.reserve(eq(10L), eq(2), anyString()))
                .thenReturn(reservation);

        mockTransaction();

        when(orders.save(any(Order.class)))
                .thenReturn(order);

        doThrow(new RuntimeException("Confirmation failed"))
                .when(inventory).confirm(100L);

        Order result = service.checkout(user, "Kandy");

        assertSame(order, result);

        verify(inventory).confirm(100L);
        verify(inventory, never()).release(anyLong());
    }

    // Test 6: Reservation release failure

    @Test
    void checkoutPreservesOriginalErrorWhenReleaseFails() {

        CartItem secondItem = new CartItem();
        secondItem.setProductId(20L);
        secondItem.setQuantity(1);

        when(carts.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of(item, secondItem));

        when(inventory.reserve(eq(10L), eq(2), anyString()))
                .thenReturn(reservation);

        when(inventory.reserve(eq(20L), eq(1), anyString()))
                .thenThrow(new RuntimeException("Reservation failed"));

        doThrow(new RuntimeException("Release failed"))
                .when(inventory).release(100L);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.checkout(user, "Kandy")
        );

        assertEquals("Reservation failed",
                exception.getMessage());

        verify(inventory).release(100L);
        verifyNoInteractions(orders, tx);
    }

    // Test 7: Retrieve customer orders

    @Test
    void getMyOrdersReturnsCustomerOrders() {

        when(orders.findByUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(order));

        List<Order> result = service.getMyOrders(1L);

        assertEquals(1, result.size());
        assertSame(order, result.get(0));
    }

    // Test 8: Retrieve all orders

    @Test
    void getAllReturnsOrders() {

        when(orders.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of(order));

        assertEquals(List.of(order), service.getAll());
    }

    // Test 9: Retrieve an existing order

    @Test
    void getByIdReturnsExistingOrder() {

        when(orders.findById(1L))
                .thenReturn(Optional.of(order));

        assertSame(order, service.getById(1L));
    }

    // Test 10: Order not found

    @Test
    void getByIdThrowsExceptionWhenOrderNotFound() {

        when(orders.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.getById(99L)
        );
    }

    // Test 11: Customer accesses their own order

    @Test
    void getForUserAllowsOrderOwner() {

        when(orders.findById(1L))
                .thenReturn(Optional.of(order));

        assertSame(order, service.getForUser(user, 1L));
    }

    // Test 12: Customer accesses another user's order

    @Test
    void getForUserRejectsUnauthorizedCustomer() {

        AuthUser anotherUser = new AuthUser(
                2L, "another@example.com", "CUSTOMER");

        when(orders.findById(1L))
                .thenReturn(Optional.of(order));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> service.getForUser(anotherUser, 1L)
        );

        assertEquals(HttpStatus.FORBIDDEN,
                exception.getStatus());
    }

    // Test 13: Administrator accesses customer order

    @Test
    void getForUserAllowsSuperAdmin() {

        AuthUser admin = new AuthUser(
                99L, "admin@example.com", "SUPER_ADMIN");

        when(orders.findById(1L))
                .thenReturn(Optional.of(order));

        assertSame(order, service.getForUser(admin, 1L));
    }

    // Test 14: Update order status

    @Test
    void updateStatusSuccessfully() {

        when(orders.findById(1L))
                .thenReturn(Optional.of(order));

        when(orders.save(order))
                .thenReturn(order);

        Order result = service.updateStatus(1L, "SHIPPED");

        assertEquals("SHIPPED", result.getStatus());

        verify(orders).save(order);
    }

    // Test 15: Normalize order status

    @Test
    void updateStatusNormalizesInput() {

        when(orders.findById(1L))
                .thenReturn(Optional.of(order));

        when(orders.save(order))
                .thenReturn(order);

        Order result = service.updateStatus(
                1L, " delivered ");

        assertEquals("DELIVERED", result.getStatus());
    }

    // Test 16: Reject invalid order status

    @Test
    void updateStatusRejectsInvalidStatus() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateStatus(1L, "INVALID")
        );

        verifyNoInteractions(orders);
    }
}
