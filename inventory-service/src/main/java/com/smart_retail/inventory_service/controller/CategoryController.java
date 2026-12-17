package com.smart_retail.inventory_service.controller;

import com.smart_retail.inventory_service.dto.Dtos.CategoryRequest;
import com.smart_retail.inventory_service.model.Category;
import com.smart_retail.inventory_service.security.JwtService;
import com.smart_retail.inventory_service.service.CategoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService service;
    private final JwtService jwt;

    public CategoryController(CategoryService service, JwtService jwt) {
        this.service = service;
        this.jwt = jwt;
    }

    @GetMapping
    public List<Category> getAll() {
        return service.getAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Category create(HttpServletRequest request, @Valid @RequestBody CategoryRequest body) {
        jwt.requireAdmin(request);
        return service.create(body);
    }

    @PutMapping("/{id}")
    public Category update(HttpServletRequest request, @PathVariable Long id,
                           @Valid @RequestBody CategoryRequest body) {
        jwt.requireAdmin(request);
        return service.update(id, body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(HttpServletRequest request, @PathVariable Long id) {
        jwt.requireAdmin(request);
        service.delete(id);
    }
}