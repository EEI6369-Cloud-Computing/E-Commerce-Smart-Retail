
package com.smart_retail.inventory_service.controller;

import com.smart_retail.inventory_service.dto.Dtos.ProductRequest;
import com.smart_retail.inventory_service.dto.Dtos.StockRequest;
import com.smart_retail.inventory_service.model.Product;
import com.smart_retail.inventory_service.security.JwtService;
import com.smart_retail.inventory_service.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.mock.web.MockHttpServletRequest;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService service;

    @Mock
    private JwtService jwt;

    @InjectMocks
    private ProductController controller;

    @Test
    void getAllReturnsProducts() {
        List<Product> products = List.of(new Product());
        when(service.getAll()).thenReturn(products);

        assertSame(products, controller.getAll());

        verify(service).getAll();
    }

    @Test
    void getByIdReturnsProduct() {
        Product product = new Product();
        when(service.getById(1L)).thenReturn(product);

        assertSame(product, controller.getById(1L));

        verify(service).getById(1L);
    }

    @Test
    void lowStockRequiresAdminAndReturnsProducts() {
        HttpServletRequest request = new MockHttpServletRequest();
        List<Product> products = List.of(new Product());

        when(service.getLowStock()).thenReturn(products);

        assertSame(products, controller.lowStock(request));

        verify(jwt).requireAdmin(request);
        verify(service).getLowStock();
    }

    @Test
    void createRequiresAdminAndCreatesProduct() {
        HttpServletRequest request = new MockHttpServletRequest();
        ProductRequest body = new ProductRequest(
                "Laptop",
                "LAP-001",
                "Test laptop",
                new BigDecimal("150000.00"),
                10,
                5,
                null
        );

        Product product = new Product();
        when(service.create(body)).thenReturn(product);

        assertSame(product, controller.create(request, body));

        verify(jwt).requireAdmin(request);
        verify(service).create(body);
    }

    @Test
    void updateRequiresAdminAndUpdatesProduct() {
        HttpServletRequest request = new MockHttpServletRequest();
        ProductRequest body = new ProductRequest(
                "Updated Laptop",
                "LAP-001",
                "Updated description",
                new BigDecimal("160000.00"),
                15,
                5,
                null
        );

        Product product = new Product();
        when(service.update(1L, body)).thenReturn(product);

        assertSame(product, controller.update(request, 1L, body));

        verify(jwt).requireAdmin(request);
        verify(service).update(1L, body);
    }

    @Test
    void setStockRequiresAdminAndUpdatesStock() {
        HttpServletRequest request = new MockHttpServletRequest();
        StockRequest body = new StockRequest(25);

        Product product = new Product();
        when(service.setStock(1L, 25)).thenReturn(product);

        assertSame(product, controller.setStock(request, 1L, body));

        verify(jwt).requireAdmin(request);
        verify(service).setStock(1L, 25);
    }

    @Test
    void deleteRequiresAdminAndDeletesProduct() {
        HttpServletRequest request = new MockHttpServletRequest();

        assertDoesNotThrow(() -> controller.delete(request, 1L));

        verify(jwt).requireAdmin(request);
        verify(service).delete(1L);
    }
}
