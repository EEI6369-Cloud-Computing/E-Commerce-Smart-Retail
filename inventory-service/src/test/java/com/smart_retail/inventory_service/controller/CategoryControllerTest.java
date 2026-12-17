
package com.smart_retail.inventory_service.controller;

import com.smart_retail.inventory_service.dto.Dtos.CategoryRequest;
import com.smart_retail.inventory_service.model.Category;
import com.smart_retail.inventory_service.security.JwtService;
import com.smart_retail.inventory_service.service.CategoryService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.mock.web.MockHttpServletRequest;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock
    private CategoryService service;

    @Mock
    private JwtService jwt;

    @InjectMocks
    private CategoryController controller;

    @Test
    void getAllReturnsCategories() {
        List<Category> categories = List.of(new Category());
        when(service.getAll()).thenReturn(categories);

        assertSame(categories, controller.getAll());

        verify(service).getAll();
    }

    @Test
    void createRequiresAdminAndCreatesCategory() {
        HttpServletRequest request = new MockHttpServletRequest();
        CategoryRequest body = new CategoryRequest(
                "Electronics",
                "Electronic products"
        );

        Category category = new Category();
        when(service.create(body)).thenReturn(category);

        assertSame(category, controller.create(request, body));

        verify(jwt).requireAdmin(request);
        verify(service).create(body);
    }

    @Test
    void updateRequiresAdminAndUpdatesCategory() {
        HttpServletRequest request = new MockHttpServletRequest();
        CategoryRequest body = new CategoryRequest(
                "Updated Electronics",
                "Updated description"
        );

        Category category = new Category();
        when(service.update(1L, body)).thenReturn(category);

        assertSame(category, controller.update(request, 1L, body));

        verify(jwt).requireAdmin(request);
        verify(service).update(1L, body);
    }

    @Test
    void deleteRequiresAdminAndDeletesCategory() {
        HttpServletRequest request = new MockHttpServletRequest();

        assertDoesNotThrow(() -> controller.delete(request, 1L));

        verify(jwt).requireAdmin(request);
        verify(service).delete(1L);
    }
}
