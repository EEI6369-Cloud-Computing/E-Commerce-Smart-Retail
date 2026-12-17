package com.smart_retail.inventory_service.service;

import com.smart_retail.inventory_service.dto.Dtos.CategoryRequest;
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
    public Category create(CategoryRequest r) {
        String name = r.name().trim();
        checkName(name, null);
        Category c = new Category();          // always a brand new row, the id is set by the database
        c.setName(name);
        c.setDescription(r.description());
        return repository.save(c);
    }

    @Transactional
    public Category update(Long id, CategoryRequest r) {
        Category c = find(id);
        String name = r.name().trim();
        checkName(name, id);
        c.setName(name);
        c.setDescription(r.description());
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

    private void checkName(String name, Long ownId) {
        repository.findByName(name).ifPresent(other -> {
            if (!other.getId().equals(ownId)) {
                throw new IllegalArgumentException("Category already exists: " + name);
            }
        });
    }
}