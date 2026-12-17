package com.smart_retail.order_service.controller;

import com.smart_retail.order_service.dto.Dtos.AddCartItemRequest;
import com.smart_retail.order_service.dto.Dtos.UpdateCartItemRequest;
import com.smart_retail.order_service.model.CartItem;
import com.smart_retail.order_service.security.AuthUser;
import com.smart_retail.order_service.security.JwtService;
import com.smart_retail.order_service.service.CartService;
import com.smart_retail.order_service.exception.ApiException;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartControllerTest {

    @Mock
    private CartService service;

    @Mock
    private JwtService jwt;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private CartController controller;

    private AuthUser customer;
    private CartItem item;

    @BeforeEach
    void setUp() {

        customer = new AuthUser(
                1L, "customer@example.com", "CUSTOMER");

        item = new CartItem();
        item.setId(1L);
        item.setUserId(1L);
        item.setProductId(10L);
        item.setProductName("Laptop");
        item.setQuantity(2);
    }

    // Test 1: Retrieve customer cart

    @Test
    void getReturnsCustomerCart() {

        when(jwt.requireCustomer(request))
                .thenReturn(customer);

        when(service.getCart(1L))
                .thenReturn(List.of(item));

        List<CartItem> result = controller.get(request);

        assertEquals(1, result.size());
        assertSame(item, result.get(0));

        verify(jwt).requireCustomer(request);
        verify(service).getCart(1L);
    }

    // Test 2: Retrieve an empty cart

    @Test
    void getReturnsEmptyCart() {

        when(jwt.requireCustomer(request))
                .thenReturn(customer);

        when(service.getCart(1L))
                .thenReturn(List.of());

        assertTrue(controller.get(request).isEmpty());

        verify(service).getCart(1L);
    }

    // Test 3: Add product to cart

    @Test
    void addSuccessfullyAddsProduct() {

        AddCartItemRequest body =
                new AddCartItemRequest(10L, 2);

        when(jwt.requireCustomer(request))
                .thenReturn(customer);

        when(service.add(1L, 10L, 2))
                .thenReturn(List.of(item));

        List<CartItem> result =
                controller.add(request, body);

        assertEquals(1, result.size());
        assertEquals(2, result.get(0).getQuantity());

        verify(service).add(1L, 10L, 2);
    }

    // Test 4: Update cart item quantity

    @Test
    void updateSuccessfullyUpdatesQuantity() {

        UpdateCartItemRequest body =
                new UpdateCartItemRequest(5);

        item.setQuantity(5);

        when(jwt.requireCustomer(request))
                .thenReturn(customer);

        when(service.updateQuantity(1L, 10L, 5))
                .thenReturn(List.of(item));

        List<CartItem> result =
                controller.update(request, 10L, body);

        assertEquals(5, result.get(0).getQuantity());

        verify(service).updateQuantity(1L, 10L, 5);
    }

    // Test 5: Remove product from cart

    @Test
    void removeSuccessfullyRemovesProduct() {

        when(jwt.requireCustomer(request))
                .thenReturn(customer);

        when(service.remove(1L, 10L))
                .thenReturn(List.of());

        List<CartItem> result =
                controller.remove(request, 10L);

        assertTrue(result.isEmpty());

        verify(service).remove(1L, 10L);
    }

    // Test 6: Reject unauthenticated access

    @Test
    void getRejectsUnauthenticatedUser() {

        when(jwt.requireCustomer(request))
                .thenThrow(new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "Please log in first"));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.get(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatus());

        verifyNoInteractions(service);
    }

    // Test 7: Reject unauthorized role

    @Test
    void addRejectsUnauthorizedRole() {

        AddCartItemRequest body =
                new AddCartItemRequest(10L, 2);

        when(jwt.requireCustomer(request))
                .thenThrow(new ApiException(
                        HttpStatus.FORBIDDEN,
                        "Customers only"));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.add(request, body)
        );

        assertEquals(HttpStatus.FORBIDDEN,
                exception.getStatus());

        verifyNoInteractions(service);
    }
}
