package com.smart_retail.inventory_service.service;

import com.smart_retail.inventory_service.model.Product;
import com.smart_retail.inventory_service.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.smart_retail.inventory_service.exception.ResourceNotFoundException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> getAll() {
        return repository.findAll();
    }

    public Product getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    public Product create(Product product) {
        return repository.save(product);
    }

    public Product update(Long id, Product updated) {
        Product p = getById(id);
        p.setName(updated.getName());
        p.setDescription(updated.getDescription());
        p.setPrice(updated.getPrice());
        p.setStockQuantity(updated.getStockQuantity());
        return repository.save(p);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }

    // Order-service will call this when someone buys something
    public Product reduceStock(Long id, int quantity) {
        Product p = getById(id);
        if (p.getStockQuantity() < quantity) {
            throw new IllegalStateException("Not enough stock for product " + id);
        }
        p.setStockQuantity(p.getStockQuantity() - quantity);
        return repository.save(p);
    }
}