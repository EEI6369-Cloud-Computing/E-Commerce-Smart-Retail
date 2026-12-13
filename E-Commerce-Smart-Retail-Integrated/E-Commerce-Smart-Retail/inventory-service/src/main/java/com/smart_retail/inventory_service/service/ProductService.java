package com.smart_retail.inventory_service.service;

import com.smart_retail.inventory_service.exception.InsufficientStockException;
import com.smart_retail.inventory_service.exception.ResourceNotFoundException;
import com.smart_retail.inventory_service.model.Product;
import com.smart_retail.inventory_service.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Product> getAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Product getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    @Transactional
    public Product create(Product product) {
        return repository.save(product);
    }

    @Transactional
    public Product update(Long id, Product updated) {
        Product p = getById(id);
        p.setName(updated.getName());
        p.setDescription(updated.getDescription());
        p.setPrice(updated.getPrice());
        p.setStockQuantity(updated.getStockQuantity());
        return repository.save(p);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getById(id));
    }

    // Locks the row so two shoppers can't buy the last item at the same moment
    @Transactional
    public Product reduceStock(Long id, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than 0");
        }
        Product p = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        if (p.getStockQuantity() < quantity) {
            throw new InsufficientStockException(
                    "Only " + p.getStockQuantity() + " left for product " + id);
        }
        p.setStockQuantity(p.getStockQuantity() - quantity);
        return p;
    }
}