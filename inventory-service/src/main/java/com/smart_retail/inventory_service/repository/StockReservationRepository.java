package com.smart_retail.inventory_service.repository;

import com.smart_retail.inventory_service.model.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {
}
