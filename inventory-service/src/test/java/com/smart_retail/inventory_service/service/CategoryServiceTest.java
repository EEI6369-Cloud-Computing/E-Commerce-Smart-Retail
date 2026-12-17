
package com.smart_retail.inventory_service.service;

import com.smart_retail.inventory_service.dto.Dtos.CategoryRequest;
import com.smart_retail.inventory_service.exception.ResourceNotFoundException;
import com.smart_retail.inventory_service.model.Category;
import com.smart_retail.inventory_service.repository.CategoryRepository;
import com.smart_retail.inventory_service.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository repository;

    @Mock
    private ProductRepository products;

    @InjectMocks
    private CategoryService service;

    private CategoryRequest request;

    @BeforeEach
    void setUp() {
        request = new CategoryRequest(
                " Electronics ",
                "Electronic products"
        );
    }

    @Test
    void getAllReturnsCategories() {
        List<Category> categories = List.of(
                new Category(),
                new Category()
        );

        when(repository.findAll()).thenReturn(categories);

        List<Category> result = service.getAll();

        assertEquals(2, result.size());
        verify(repository).findAll();
    }

    @Test
    void createSavesCategoryWithTrimmedName() {
        when(repository.findByName("Electronics"))
                .thenReturn(Optional.empty());

        when(repository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Category result = service.create(request);

        assertEquals("Electronics", result.getName());
        assertEquals("Electronic products", result.getDescription());

        verify(repository).save(any(Category.class));
    }

    @Test
    void createThrowsExceptionWhenCategoryNameAlreadyExists() {
        Category existing = new Category();
        existing.setId(1L);
        existing.setName("Electronics");

        when(repository.findByName("Electronics"))
                .thenReturn(Optional.of(existing));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.create(request)
        );

        assertEquals(
                "Category already exists: Electronics",
                exception.getMessage()
        );

        verify(repository, never()).save(any(Category.class));
    }

    @Test
    void updateChangesExistingCategory() {
        Category existing = new Category();
        existing.setId(1L);
        existing.setName("Old Category");

        when(repository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(repository.findByName("Electronics"))
                .thenReturn(Optional.empty());

        when(repository.save(existing)).thenReturn(existing);

        Category result = service.update(1L, request);

        assertEquals("Electronics", result.getName());
        assertEquals("Electronic products", result.getDescription());

        verify(repository).save(existing);
    }

    @Test
    void updateAllowsCategoryToKeepItsExistingName() {
        Category existing = new Category();
        existing.setId(1L);
        existing.setName("Electronics");

        when(repository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(repository.findByName("Electronics"))
                .thenReturn(Optional.of(existing));

        when(repository.save(existing)).thenReturn(existing);

        Category result = service.update(1L, request);

        assertEquals("Electronics", result.getName());

        verify(repository).save(existing);
    }

    @Test
    void updateThrowsExceptionWhenNameBelongsToAnotherCategory() {
        Category existing = new Category();
        existing.setId(1L);

        Category another = new Category();
        another.setId(2L);
        another.setName("Electronics");

        when(repository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(repository.findByName("Electronics"))
                .thenReturn(Optional.of(another));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.update(1L, request)
        );

        assertEquals(
                "Category already exists: Electronics",
                exception.getMessage()
        );

        verify(repository, never()).save(any(Category.class));
    }

    @Test
    void updateThrowsExceptionWhenCategoryDoesNotExist() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.update(99L, request)
        );

        verify(repository, never()).save(any(Category.class));
    }

    @Test
    void deleteRemovesCategoryWhenItHasNoProducts() {
        Category existing = new Category();
        existing.setId(1L);
        existing.setName("Electronics");

        when(repository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(products.existsByCategoryId(1L))
                .thenReturn(false);

        service.delete(1L);

        verify(products).existsByCategoryId(1L);
        verify(repository).delete(existing);
    }

    @Test
    void deleteThrowsExceptionWhenCategoryHasProducts() {
        Category existing = new Category();
        existing.setId(1L);
        existing.setName("Electronics");

        when(repository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(products.existsByCategoryId(1L))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.delete(1L)
        );

        assertEquals(
                "This category still has products. Move or delete them first.",
                exception.getMessage()
        );

        verify(repository, never()).delete(any(Category.class));
    }

    @Test
    void deleteThrowsExceptionWhenCategoryDoesNotExist() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.delete(99L)
        );

        verify(products, never()).existsByCategoryId(anyLong());
        verify(repository, never()).delete(any(Category.class));
    }
}
