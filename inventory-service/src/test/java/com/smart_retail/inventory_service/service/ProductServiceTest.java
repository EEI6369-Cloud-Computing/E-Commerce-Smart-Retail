
package com.smart_retail.inventory_service.service;

import com.smart_retail.inventory_service.dto.Dtos.ProductRequest;
import com.smart_retail.inventory_service.exception.ResourceNotFoundException;
import com.smart_retail.inventory_service.model.Product;
import com.smart_retail.inventory_service.repository.CategoryRepository;
import com.smart_retail.inventory_service.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @Mock
    private CategoryRepository categories;

    @InjectMocks
    private ProductService service;

    private ProductRequest request;

    @BeforeEach
    void setUp() {
        request = new ProductRequest(
                "Wireless Mouse",
                "MOUSE-001",
                "Wireless optical mouse",
                new BigDecimal("2500.00"),
                20,
                5,
                1L
        );
    }

    @Test
    void getAllReturnsProducts() {
        List<Product> products = List.of(new Product(), new Product());
        when(repository.findAll()).thenReturn(products);

        List<Product> result = service.getAll();

        assertEquals(2, result.size());
        verify(repository).findAll();
    }

    @Test
    void getLowStockReturnsProducts() {
        List<Product> products = List.of(new Product());
        when(repository.findLowStock()).thenReturn(products);

        List<Product> result = service.getLowStock();

        assertEquals(1, result.size());
        verify(repository).findLowStock();
    }

    @Test
    void getByIdReturnsProductWhenFound() {
        Product product = new Product();
        product.setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(product));

        Product result = service.getById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void getByIdThrowsExceptionWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.getById(99L));
    }

    @Test
    void createSavesNewProduct() {
        when(repository.findBySku("MOUSE-001")).thenReturn(Optional.empty());
        when(categories.existsById(1L)).thenReturn(true);
        when(repository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product result = service.create(request);

        assertEquals("Wireless Mouse", result.getName());
        assertEquals("MOUSE-001", result.getSku());
        assertEquals(new BigDecimal("2500.00"), result.getPrice());
        assertEquals(20, result.getStockQuantity());
        assertEquals(5, result.getLowStockThreshold());
        assertEquals(1L, result.getCategoryId());

        verify(repository).save(any(Product.class));
    }

    @Test
    void createUsesDefaultLowStockThresholdWhenNull() {
        ProductRequest requestWithoutThreshold = new ProductRequest(
                "Keyboard",
                "KEY-001",
                "USB keyboard",
                new BigDecimal("3500.00"),
                10,
                null,
                null
        );

        when(repository.findBySku("KEY-001")).thenReturn(Optional.empty());
        when(repository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product result = service.create(requestWithoutThreshold);

        assertEquals(5, result.getLowStockThreshold());
        assertNull(result.getCategoryId());
    }

    @Test
    void createThrowsExceptionWhenSkuAlreadyExists() {
        Product existing = new Product();
        existing.setId(10L);

        when(repository.findBySku("MOUSE-001")).thenReturn(Optional.of(existing));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.create(request)
        );

        assertEquals("SKU already exists: MOUSE-001", exception.getMessage());
        verify(repository, never()).save(any(Product.class));
    }

    @Test
    void createThrowsExceptionWhenCategoryDoesNotExist() {
        when(repository.findBySku("MOUSE-001")).thenReturn(Optional.empty());
        when(categories.existsById(1L)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.create(request)
        );

        assertEquals("Category not found: 1", exception.getMessage());
        verify(repository, never()).save(any(Product.class));
    }

    @Test
    void updateChangesExistingProduct() {
        Product existing = new Product();
        existing.setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.findBySku("MOUSE-001")).thenReturn(Optional.empty());
        when(categories.existsById(1L)).thenReturn(true);
        when(repository.save(existing)).thenReturn(existing);

        Product result = service.update(1L, request);

        assertEquals(1L, result.getId());
        assertEquals("Wireless Mouse", result.getName());
        assertEquals("MOUSE-001", result.getSku());
        verify(repository).save(existing);
    }

    @Test
    void updateAllowsSameProductToKeepItsSku() {
        Product existing = new Product();
        existing.setId(1L);

        Product sameProductWithSku = new Product();
        sameProductWithSku.setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.findBySku("MOUSE-001")).thenReturn(Optional.of(sameProductWithSku));
        when(categories.existsById(1L)).thenReturn(true);
        when(repository.save(existing)).thenReturn(existing);

        Product result = service.update(1L, request);

        assertEquals("MOUSE-001", result.getSku());
        verify(repository).save(existing);
    }

    @Test
    void updateThrowsExceptionWhenSkuBelongsToAnotherProduct() {
        Product existing = new Product();
        existing.setId(1L);

        Product anotherProduct = new Product();
        anotherProduct.setId(2L);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.findBySku("MOUSE-001")).thenReturn(Optional.of(anotherProduct));

        assertThrows(IllegalArgumentException.class,
                () -> service.update(1L, request));

        verify(repository, never()).save(any(Product.class));
    }

    @Test
    void setStockUpdatesStockQuantity() {
        Product product = new Product();
        product.setId(1L);
        product.setStockQuantity(10);

        when(repository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));

        Product result = service.setStock(1L, 25);

        assertEquals(25, result.getStockQuantity());
        verify(repository).findByIdForUpdate(1L);
    }

    @Test
    void setStockThrowsExceptionWhenProductNotFound() {
        when(repository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.setStock(99L, 25));
    }

    @Test
    void deleteRemovesExistingProduct() {
        Product product = new Product();
        product.setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(product));

        service.delete(1L);

        verify(repository).delete(product);
    }

    @Test
    void deleteThrowsExceptionWhenProductNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.delete(99L));

        verify(repository, never()).delete(any(Product.class));
    }
}
