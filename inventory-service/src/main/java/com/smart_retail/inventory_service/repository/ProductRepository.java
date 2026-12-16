package com.smart_retail.inventory_service.repository;

import com.smart_retail.inventory_service.model.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);

    Optional<Product> findBySku(String sku);

    boolean existsByCategoryId(Long categoryId);

    @Query("select p from Product p where p.stockQuantity <= coalesce(p.lowStockThreshold, 5) order by p.stockQuantity asc")
    List<Product> findLowStock();
}
