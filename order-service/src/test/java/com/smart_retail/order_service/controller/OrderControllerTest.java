package com.smart_retail.order_service.controller;

import com.smart_retail.order_service.dto.Dtos.CheckoutRequest;
import com.smart_retail.order_service.dto.Dtos.StatusRequest;
import com.smart_retail.order_service.exception.ApiException;
import com.smart_retail.order_service.model.Order;
import com.smart_retail.order_service.security.AuthUser;
import com.smart_retail.order_service.security.JwtService;
import com.smart_retail.order_service.service.OrderService;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderService service;

    @Mock
    private JwtService jwt;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private OrderController controller;

    private AuthUser customer;
    private AuthUser admin;
    private Order order;

    @BeforeEach
    void setUp() {

        customer = new AuthUser(
                1L, "customer@example.com", "CUSTOMER");

        admin = new AuthUser(
                99L, "admin@example.com", "SUPER_ADMIN");

        order = new Order();
        order.setId(1L);
        order.setUserId(1L);
        order.setCustomerEmail("customer@example.com");
        order.setShippingAddress("Kandy");
        order.setStatus("CONFIRMED");
        order.setTotalPrice(new BigDecimal("200.00"));
    }

    // Test 1: Successful checkout

    @Test
    void checkoutSuccessfullyCreatesOrder() {

        CheckoutRequest body =
                new CheckoutRequest("Kandy");

        when(jwt.requireCustomer(request))
                .thenReturn(customer);

        when(service.checkout(customer, "Kandy"))
                .thenReturn(order);

        Order result = controller.checkout(request, body);

        assertSame(order, result);
        assertEquals("CONFIRMED", result.getStatus());
        assertEquals(new BigDecimal("200.00"),
                result.getTotalPrice());

        verify(jwt).requireCustomer(request);
        verify(service).checkout(customer, "Kandy");
    }

    // Test 2: Retrieve customer orders

    @Test
    void myOrdersReturnsCustomerOrders() {

        when(jwt.requireCustomer(request))
                .thenReturn(customer);

        when(service.getMyOrders(1L))
                .thenReturn(List.of(order));

        List<Order> result = controller.myOrders(request);

        assertEquals(1, result.size());
        assertSame(order, result.get(0));

        verify(service).getMyOrders(1L);
    }

    // Test 3: Retrieve empty order history

    @Test
    void myOrdersReturnsEmptyList() {

        when(jwt.requireCustomer(request))
                .thenReturn(customer);

        when(service.getMyOrders(1L))
                .thenReturn(List.of());

        assertTrue(controller.myOrders(request).isEmpty());

        verify(service).getMyOrders(1L);
    }

    // Test 4: Administrator retrieves all orders

    @Test
    void getAllReturnsOrdersForAdmin() {

        when(service.getAll())
                .thenReturn(List.of(order));

        List<Order> result = controller.getAll(request);

        assertEquals(1, result.size());
        assertSame(order, result.get(0));

        verify(jwt).requireAdmin(request);
        verify(service).getAll();
    }

    // Test 5: Administrator updates order status

    @Test
    void updateStatusSuccessfully() {

        StatusRequest body =
                new StatusRequest("SHIPPED");

        order.setStatus("SHIPPED");

        when(service.updateStatus(1L, "SHIPPED"))
                .thenReturn(order);

        Order result =
                controller.updateStatus(request, 1L, body);

        assertEquals("SHIPPED", result.getStatus());

        verify(jwt).requireAdmin(request);
        verify(service).updateStatus(1L, "SHIPPED");
    }

    // Test 6: Customer retrieves their order

    @Test
    void getByIdReturnsCustomerOrder() {

        when(jwt.requireLogin(request))
                .thenReturn(customer);

        when(service.getForUser(customer, 1L))
                .thenReturn(order);

        Order result = controller.getById(request, 1L);

        assertSame(order, result);
        assertEquals(1L, result.getId());

        verify(service).getForUser(customer, 1L);
    }

    // Test 7: Administrator retrieves a customer order

    @Test
    void getByIdReturnsOrderForAdmin() {

        when(jwt.requireLogin(request))
                .thenReturn(admin);

        when(service.getForUser(admin, 1L))
                .thenReturn(order);

        Order result = controller.getById(request, 1L);

        assertSame(order, result);

        verify(service).getForUser(admin, 1L);
    }

    // Test 8: Reject unauthenticated checkout

    @Test
    void checkoutRejectsUnauthenticatedUser() {

        CheckoutRequest body =
                new CheckoutRequest("Kandy");

        when(jwt.requireCustomer(request))
                .thenThrow(new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "Please log in first"));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.checkout(request, body)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatus());

        verifyNoInteractions(service);
    }

    // Test 9: Reject unauthorized access to all orders

    @Test
    void getAllRejectsUnauthorizedUser() {

        doThrow(new ApiException(
                HttpStatus.FORBIDDEN,
                "Administrators only"))
                .when(jwt).requireAdmin(request);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.getAll(request)
        );

        assertEquals(HttpStatus.FORBIDDEN,
                exception.getStatus());

        verifyNoInteractions(service);
    }

    // Test 10: Reject unauthorized status updates

    @Test
    void updateStatusRejectsUnauthorizedUser() {

        StatusRequest body =
                new StatusRequest("SHIPPED");

        doThrow(new ApiException(
                HttpStatus.FORBIDDEN,
                "Administrators only"))
                .when(jwt).requireAdmin(request);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.updateStatus(request, 1L, body)
        );

        assertEquals(HttpStatus.FORBIDDEN,
                exception.getStatus());

        verifyNoInteractions(service);
    }

    // Test 11: Reject unauthenticated order retrieval

    @Test
    void getByIdRejectsUnauthenticatedUser() {

        when(jwt.requireLogin(request))
                .thenThrow(new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "Please log in first"));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.getById(request, 1L)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatus());

        verifyNoInteractions(service);
    }
}
