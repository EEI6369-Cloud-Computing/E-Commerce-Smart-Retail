package com.smart_retail.inventory_service.controller;

import com.smart_retail.inventory_service.dto.Dtos.ProductRequest;
import com.smart_retail.inventory_service.dto.Dtos.StockRequest;
import com.smart_retail.inventory_service.model.Product;
import com.smart_retail.inventory_service.security.JwtService;
import com.smart_retail.inventory_service.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;
    private final JwtService jwt;

    public ProductController(ProductService service, JwtService jwt) {
        this.service = service;
        this.jwt = jwt;
    }

    // ---- anyone can browse ----

    @GetMapping
    public List<Product> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // ---- Super Admin only ----

    @GetMapping("/low-stock")
    public List<Product> lowStock(HttpServletRequest request) {
        jwt.requireAdmin(request);
        return service.getLowStock();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(HttpServletRequest request, @Valid @RequestBody ProductRequest body) {
        jwt.requireAdmin(request);
        return service.create(body);
    }
    
    @PutMapping("/{id}")
    public Product update(HttpServletRequest request, @PathVariable Long id,
                        @Valid @RequestBody ProductRequest body) {
        jwt.requireAdmin(request);
        return service.update(id, body);
    }

    @PutMapping("/{id}/stock")
    public Product setStock(HttpServletRequest request, @PathVariable Long id, @Valid @RequestBody StockRequest body) {
        jwt.requireAdmin(request);
        return service.setStock(id, body.stockQuantity());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(HttpServletRequest request, @PathVariable Long id) {
        jwt.requireAdmin(request);
        service.delete(id);
    }
}
