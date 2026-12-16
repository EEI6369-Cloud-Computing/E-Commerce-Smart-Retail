package com.smart_retail.order_service.controller;

import com.smart_retail.order_service.dto.Dtos.AddCartItemRequest;
import com.smart_retail.order_service.dto.Dtos.UpdateCartItemRequest;
import com.smart_retail.order_service.model.CartItem;
import com.smart_retail.order_service.security.JwtService;
import com.smart_retail.order_service.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Customers only. Every call works on the logged-in customer's own cart.
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService service;
    private final JwtService jwt;

    public CartController(CartService service, JwtService jwt) {
        this.service = service;
        this.jwt = jwt;
    }

    @GetMapping
    public List<CartItem> get(HttpServletRequest request) {
        return service.getCart(jwt.requireCustomer(request).id());
    }

    @PostMapping("/items")
    public List<CartItem> add(HttpServletRequest request, @Valid @RequestBody AddCartItemRequest body) {
        return service.add(jwt.requireCustomer(request).id(), body.productId(), body.quantity());
    }

    @PutMapping("/items/{productId}")
    public List<CartItem> update(HttpServletRequest request, @PathVariable Long productId,
                                 @Valid @RequestBody UpdateCartItemRequest body) {
        return service.updateQuantity(jwt.requireCustomer(request).id(), productId, body.quantity());
    }

    @DeleteMapping("/items/{productId}")
    public List<CartItem> remove(HttpServletRequest request, @PathVariable Long productId) {
        return service.remove(jwt.requireCustomer(request).id(), productId);
    }
}
