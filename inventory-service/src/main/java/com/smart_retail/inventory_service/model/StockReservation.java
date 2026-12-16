package com.smart_retail.inventory_service.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

// One row per "held" item during checkout. Status: RESERVED -> CONFIRMED or RELEASED
@Entity
@Table(name = "stock_reservations")
@Getter @Setter
@NoArgsConstructor
public class StockReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;
    private Integer quantity;
    private String orderRef;
    private String status;
    private LocalDateTime createdAt;
}
