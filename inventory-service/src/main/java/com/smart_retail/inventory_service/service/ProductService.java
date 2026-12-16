package com.smart_retail.inventory_service.service;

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
    public Product create(Product product) {
        product.setId(null);   // a new product must never overwrite an existing one
        checkRules(product, null);
        if (product.getLowStockThreshold() == null) product.setLowStockThreshold(5);
        return repository.save(product);
    }

    @Transactional
    public Product update(Long id, Product updated) {
        Product p = getById(id);
        checkRules(updated, id);
        p.setName(updated.getName());
        p.setSku(updated.getSku());
        p.setDescription(updated.getDescription());
        p.setPrice(updated.getPrice());
        p.setStockQuantity(updated.getStockQuantity());
        p.setLowStockThreshold(updated.getLowStockThreshold() == null ? 5 : updated.getLowStockThreshold());
        p.setCategoryId(updated.getCategoryId());
        return repository.save(p);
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

    private void checkRules(Product p, Long ownId) {
        repository.findBySku(p.getSku()).ifPresent(other -> {
            if (!other.getId().equals(ownId)) {
                throw new IllegalArgumentException("SKU already exists: " + p.getSku());
            }
        });
        if (p.getCategoryId() != null && !categories.existsById(p.getCategoryId())) {
            throw new IllegalArgumentException("Category not found: " + p.getCategoryId());
        }
    }
}
