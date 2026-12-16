package com.smart_retail.inventory_service.service;

import com.smart_retail.inventory_service.exception.ResourceNotFoundException;
import com.smart_retail.inventory_service.model.Category;
import com.smart_retail.inventory_service.repository.CategoryRepository;
import com.smart_retail.inventory_service.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repository;
    private final ProductRepository products;

    public CategoryService(CategoryRepository repository, ProductRepository products) {
        this.repository = repository;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public List<Category> getAll() {
        return repository.findAll();
    }

    @Transactional
    public Category create(Category c) {
        c.setId(null);
        checkName(c, null);
        return repository.save(c);
    }

    @Transactional
    public Category update(Long id, Category updated) {
        Category c = find(id);
        checkName(updated, id);
        c.setName(updated.getName());
        c.setDescription(updated.getDescription());
        return repository.save(c);
    }

    @Transactional
    public void delete(Long id) {
        Category c = find(id);
        if (products.existsByCategoryId(id)) {
            throw new IllegalArgumentException("This category still has products. Move or delete them first.");
        }
        repository.delete(c);
    }

    private Category find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    private void checkName(Category c, Long ownId) {
        repository.findByName(c.getName()).ifPresent(other -> {
            if (!other.getId().equals(ownId)) {
                throw new IllegalArgumentException("Category already exists: " + c.getName());
            }
        });
    }
}
