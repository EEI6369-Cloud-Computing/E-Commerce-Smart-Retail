package com.smart_retail.inventory_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    // Unique stock keeping unit. Column stays nullable so old rows (created before SKU existed) still load.
    @NotBlank
    @Column(unique = true)
    private String sku;

    private String description;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @NotNull
    @Min(0)
    private Integer stockQuantity;

    // Shown as "low stock" when stockQuantity is at or below this number (empty means 5)
    @Min(0)
    private Integer lowStockThreshold;

    private Long categoryId;
}
