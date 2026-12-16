package com.smart_retail.inventory_service.service;

import com.smart_retail.inventory_service.dto.Dtos.ReservationResponse;
import com.smart_retail.inventory_service.dto.Dtos.ReserveRequest;
import com.smart_retail.inventory_service.exception.InsufficientStockException;
import com.smart_retail.inventory_service.exception.ResourceNotFoundException;
import com.smart_retail.inventory_service.model.Product;
import com.smart_retail.inventory_service.model.StockReservation;
import com.smart_retail.inventory_service.repository.ProductRepository;
import com.smart_retail.inventory_service.repository.StockReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Think of a shop assistant putting an item aside for a customer:
 * reserve = put aside (stock goes down now), confirm = customer paid, release = put it back on the shelf.
 */
@Service
public class ReservationService {

    private final ProductRepository products;
    private final StockReservationRepository reservations;

    public ReservationService(ProductRepository products, StockReservationRepository reservations) {
        this.products = products;
        this.reservations = reservations;
    }

    @Transactional
    public ReservationResponse reserve(ReserveRequest r) {
        Product p = products.findByIdForUpdate(r.productId())     // row lock: no two shoppers get the last item
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + r.productId()));
        if (p.getStockQuantity() < r.quantity()) {
            throw new InsufficientStockException("Only " + p.getStockQuantity() + " left for " + p.getName());
        }
        p.setStockQuantity(p.getStockQuantity() - r.quantity());

        StockReservation s = new StockReservation();
        s.setProductId(p.getId());
        s.setQuantity(r.quantity());
        s.setOrderRef(r.orderRef());
        s.setStatus("RESERVED");
        s.setCreatedAt(LocalDateTime.now());
        reservations.save(s);

        return new ReservationResponse(s.getId(), p.getId(), p.getName(), p.getSku(), p.getPrice());
    }

    @Transactional
    public void confirm(Long reservationId) {
        StockReservation s = find(reservationId);
        if ("RESERVED".equals(s.getStatus())) {
            s.setStatus("CONFIRMED");
        }
    }

    @Transactional
    public void release(Long reservationId) {
        StockReservation s = find(reservationId);
        if (!"RESERVED".equals(s.getStatus())) {
            return;   // already confirmed or released, nothing to put back
        }
        products.findByIdForUpdate(s.getProductId())
                .ifPresent(p -> p.setStockQuantity(p.getStockQuantity() + s.getQuantity()));
        s.setStatus("RELEASED");
    }

    private StockReservation find(Long id) {
        return reservations.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + id));
    }
}
