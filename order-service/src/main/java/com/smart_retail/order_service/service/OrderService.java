package com.smart_retail.order_service.service;

import com.smart_retail.order_service.client.InventoryClient;
import com.smart_retail.order_service.dto.OrderRequest;
import com.smart_retail.order_service.dto.ProductResponse;
import com.smart_retail.order_service.exception.ResourceNotFoundException;
import com.smart_retail.order_service.model.Order;
import com.smart_retail.order_service.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final InventoryClient inventoryClient;

    public OrderService(OrderRepository repository, InventoryClient inventoryClient) {
        this.repository = repository;
        this.inventoryClient = inventoryClient;
    }

    public Order placeOrder(OrderRequest request) {
        if (request.productId() == null || request.quantity() == null || request.quantity() <= 0) {
            throw new IllegalArgumentException("productId and a positive quantity are required");
        }

        // Ask inventory to reduce the stock. It throws an error if the product
        // doesn't exist or there isn't enough stock.
        ProductResponse product = inventoryClient.reduceStock(request.productId(), request.quantity());

        Order order = new Order();
        order.setProductId(product.id());
        order.setProductName(product.name());
        order.setQuantity(request.quantity());
        order.setTotalPrice(product.price() * request.quantity());
        order.setStatus("CONFIRMED");
        order.setCreatedAt(LocalDateTime.now());

        return repository.save(order);
    }

    public List<Order> getAll() {
        return repository.findAll();
    }

    public Order getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }
}