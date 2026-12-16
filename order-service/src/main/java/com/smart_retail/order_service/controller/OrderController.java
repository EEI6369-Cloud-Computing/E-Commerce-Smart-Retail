package com.smart_retail.order_service.controller;

import com.smart_retail.order_service.dto.Dtos.CheckoutRequest;
import com.smart_retail.order_service.dto.Dtos.StatusRequest;
import com.smart_retail.order_service.model.Order;
import com.smart_retail.order_service.security.AuthUser;
import com.smart_retail.order_service.security.JwtService;
import com.smart_retail.order_service.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;
    private final JwtService jwt;

    public OrderController(OrderService service, JwtService jwt) {
        this.service = service;
        this.jwt = jwt;
    }

    // ---- Customer ----

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public Order checkout(HttpServletRequest request, @Valid @RequestBody CheckoutRequest body) {
        AuthUser user = jwt.requireCustomer(request);
        return service.checkout(user, body.shippingAddress());
    }

    @GetMapping("/my")
    public List<Order> myOrders(HttpServletRequest request) {
        return service.getMyOrders(jwt.requireCustomer(request).id());
    }

    // ---- Super Admin ----

    @GetMapping
    public List<Order> getAll(HttpServletRequest request) {
        jwt.requireAdmin(request);
        return service.getAll();
    }

    @PutMapping("/{id}/status")
    public Order updateStatus(HttpServletRequest request, @PathVariable Long id,
                              @Valid @RequestBody StatusRequest body) {
        jwt.requireAdmin(request);
        return service.updateStatus(id, body.status());
    }

    // ---- Owner or Super Admin ----

    @GetMapping("/{id}")
    public Order getById(HttpServletRequest request, @PathVariable Long id) {
        return service.getForUser(jwt.requireLogin(request), id);
    }
}
