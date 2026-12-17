package com.smart_retail.inventory_service.service;

import com.smart_retail.inventory_service.dto.Dtos.ProductRequest;
import com.smart_retail.inventory_service.exception.ResourceNotFoundException;
import com.smart_retail.inventory_service.model.Product;
import com.smart_retail.inventory_service.repository.CategoryRepository;
import com.smart_retail.inventory_service.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final CategoryRepository categories;

    public ProductService(ProductRepository repository, CategoryRepository categories) {
        this.repository = repository;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public List<Product> getAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Product> getLowStock() {
        return repository.findLowStock();
    }

    @Transactional(readOnly = true)
    public Product getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    @Transactional
    public Product create(ProductRequest r) {
        checkRules(r, null);
        Product p = new Product();            // always a brand new row
        apply(p, r);
        return repository.save(p);
    }

    @Transactional
    public Product update(Long id, ProductRequest r) {
        Product p = getById(id);
        checkRules(r, id);
        apply(p, r);
        return repository.save(p);
    }

    // Only these fields can ever come from the client. The id is never touched.
    private void apply(Product p, ProductRequest r) {
        p.setName(r.name());
        p.setSku(r.sku());
        p.setDescription(r.description());
        p.setPrice(r.price());
        p.setStockQuantity(r.stockQuantity());
        p.setLowStockThreshold(r.lowStockThreshold() == null ? 5 : r.lowStockThreshold());
        p.setCategoryId(r.categoryId());
    }

    private void checkRules(ProductRequest r, Long ownId) {
        repository.findBySku(r.sku()).ifPresent(other -> {
            if (!other.getId().equals(ownId)) {
                throw new IllegalArgumentException("SKU already exists: " + r.sku());
            }
        });
        if (r.categoryId() != null && !categories.existsById(r.categoryId())) {
            throw new IllegalArgumentException("Category not found: " + r.categoryId());
        }
    }

    @Transactional
    public Product setStock(Long id, int stockQuantity) {
        Product p = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        p.setStockQuantity(stockQuantity);
        return p;
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getById(id));
    }
}
