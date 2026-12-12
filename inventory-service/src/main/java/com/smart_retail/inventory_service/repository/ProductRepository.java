package com.smart_retail.inventory_service.repository;

import com.smart_retail.inventory_service.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}