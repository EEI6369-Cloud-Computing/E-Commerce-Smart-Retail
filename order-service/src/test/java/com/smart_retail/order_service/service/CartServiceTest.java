
package com.smart_retail.order_service.service;

import com.smart_retail.order_service.client.InventoryClient;
import com.smart_retail.order_service.dto.Dtos.ProductResponse;
import com.smart_retail.order_service.exception.InsufficientStockException;
import com.smart_retail.order_service.exception.ResourceNotFoundException;
import com.smart_retail.order_service.model.CartItem;
import com.smart_retail.order_service.repository.CartItemRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartItemRepository carts;

    @Mock
    private InventoryClient inventory;

    @InjectMocks
    private CartService service;

    private CartItem item;
    private ProductResponse product;

    @BeforeEach
    void setUp() {

        product = new ProductResponse(
                1L,
                "Laptop",
                "LAP-001",
                new BigDecimal("1500.00"),
                10
        );

        item = new CartItem();
        item.setId(1L);
        item.setUserId(1L);
        item.setProductId(1L);
        item.setProductName("Laptop");
        item.setSku("LAP-001");
        item.setUnitPrice(new BigDecimal("1500.00"));
        item.setQuantity(2);
    }

    // Test 1: Retrieve existing cart items

    @Test
    void getCartReturnsItems() {

        when(carts.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of(item));

        List<CartItem> result = service.getCart(1L);

        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getProductName());
        assertEquals(2, result.get(0).getQuantity());

        verify(carts).findByUserIdOrderByIdAsc(1L);
    }

    // Test 2: Retrieve an empty cart

    @Test
    void getCartReturnsEmptyList() {

        when(carts.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of());

        List<CartItem> result = service.getCart(1L);

        assertTrue(result.isEmpty());
    }

    // Test 3: Add a new product to the cart

    @Test
    void addCreatesNewCartItem() {

        when(inventory.getProduct(1L))
                .thenReturn(product);

        when(carts.findByUserIdAndProductId(1L, 1L))
                .thenReturn(Optional.empty());

        service.add(1L, 1L, 3);

        ArgumentCaptor<CartItem> captor =
                ArgumentCaptor.forClass(CartItem.class);

        verify(carts).save(captor.capture());

        CartItem savedItem = captor.getValue();

        assertEquals(1L, savedItem.getUserId());
        assertEquals(1L, savedItem.getProductId());
        assertEquals("Laptop", savedItem.getProductName());
        assertEquals("LAP-001", savedItem.getSku());
        assertEquals(3, savedItem.getQuantity());
        assertEquals(new BigDecimal("1500.00"),
                savedItem.getUnitPrice());

        verify(carts).findByUserIdOrderByIdAsc(1L);
    }

    // Test 4: Increase the quantity of an existing item

    @Test
    void addIncreasesExistingItemQuantity() {

        when(inventory.getProduct(1L))
                .thenReturn(product);

        when(carts.findByUserIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(item));

        when(carts.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of(item));

        List<CartItem> result = service.add(1L, 1L, 3);

        assertEquals(5, item.getQuantity());
        assertEquals(5, result.get(0).getQuantity());

        verify(carts).save(item);
    }

    // Test 5: Reject quantities exceeding available stock

    @Test
    void addThrowsExceptionWhenStockIsInsufficient() {

        when(inventory.getProduct(1L))
                .thenReturn(product);

        when(carts.findByUserIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(item));

        assertThrows(
                InsufficientStockException.class,
                () -> service.add(1L, 1L, 9)
        );

        assertEquals(2, item.getQuantity());

        verify(carts, never()).save(any(CartItem.class));
    }

    // Test 6: Allow quantity equal to available stock

    @Test
    void addAllowsQuantityEqualToAvailableStock() {

        when(inventory.getProduct(1L))
                .thenReturn(product);

        when(carts.findByUserIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(item));

        service.add(1L, 1L, 8);

        assertEquals(10, item.getQuantity());

        verify(carts).save(item);
    }

    // Test 7: Successfully update cart item quantity

    @Test
    void updateQuantitySuccessfully() {

        when(carts.findByUserIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(item));

        when(inventory.getProduct(1L))
                .thenReturn(product);

        when(carts.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of(item));

        List<CartItem> result =
                service.updateQuantity(1L, 1L, 5);

        assertEquals(5, item.getQuantity());
        assertEquals(5, result.get(0).getQuantity());

        verify(carts).save(item);
    }

    // Test 8: Reject updating a nonexistent cart item

    @Test
    void updateQuantityThrowsExceptionWhenItemNotFound() {

        when(carts.findByUserIdAndProductId(1L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.updateQuantity(1L, 1L, 5)
        );

        verify(carts, never()).save(any(CartItem.class));
        verifyNoInteractions(inventory);
    }

    // Test 9: Reject updates exceeding available stock

    @Test
    void updateQuantityThrowsExceptionWhenStockIsInsufficient() {

        when(carts.findByUserIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(item));

        when(inventory.getProduct(1L))
                .thenReturn(product);

        assertThrows(
                InsufficientStockException.class,
                () -> service.updateQuantity(1L, 1L, 15)
        );

        assertEquals(2, item.getQuantity());

        verify(carts, never()).save(any(CartItem.class));
    }

    // Test 10: Remove an existing cart item

    @Test
    void removeDeletesExistingCartItem() {

        when(carts.findByUserIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(item));

        when(carts.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of());

        List<CartItem> result = service.remove(1L, 1L);

        assertTrue(result.isEmpty());

        verify(carts).delete(item);
    }

    // Test 11: Remove a nonexistent cart item

    @Test
    void removeDoesNothingWhenItemDoesNotExist() {

        when(carts.findByUserIdAndProductId(1L, 1L))
                .thenReturn(Optional.empty());

        when(carts.findByUserIdOrderByIdAsc(1L))
                .thenReturn(List.of());

        List<CartItem> result = service.remove(1L, 1L);

        assertTrue(result.isEmpty());

        verify(carts, never()).delete(any(CartItem.class));
    }
}
