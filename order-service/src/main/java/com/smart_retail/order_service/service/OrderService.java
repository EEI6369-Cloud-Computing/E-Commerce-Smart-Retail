package com.smart_retail.order_service.service;

import com.smart_retail.order_service.client.InventoryClient;
import com.smart_retail.order_service.dto.Dtos.ReservationResponse;
import com.smart_retail.order_service.exception.ApiException;
import com.smart_retail.order_service.exception.ResourceNotFoundException;
import com.smart_retail.order_service.model.CartItem;
import com.smart_retail.order_service.model.Order;
import com.smart_retail.order_service.model.OrderItem;
import com.smart_retail.order_service.repository.CartItemRepository;
import com.smart_retail.order_service.repository.OrderRepository;
import com.smart_retail.order_service.security.AuthUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final Set<String> STATUSES = Set.of("CONFIRMED", "PROCESSING", "SHIPPED", "DELIVERED");

    private final OrderRepository orders;
    private final CartItemRepository carts;
    private final InventoryClient inventory;
    private final TransactionTemplate tx;

    public OrderService(OrderRepository orders, CartItemRepository carts,
                        InventoryClient inventory, TransactionTemplate tx) {
        this.orders = orders;
        this.carts = carts;
        this.inventory = inventory;
        this.tx = tx;
    }

    /**
     * Checkout in three moves:
     * 1) reserve every cart item in inventory (if one fails, put the earlier ones back),
     * 2) save the order with a price/name/SKU snapshot and empty the cart,
     * 3) tell inventory the reservations are confirmed.
     */
    public Order checkout(AuthUser user, String shippingAddress) {
        List<CartItem> cart = carts.findByUserIdOrderByIdAsc(user.id());
        if (cart.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty");
        }

        String orderRef = UUID.randomUUID().toString();
        List<ReservationResponse> reserved = new ArrayList<>();
        try {
            for (CartItem c : cart) {
                reserved.add(inventory.reserve(c.getProductId(), c.getQuantity(), orderRef));
            }
        } catch (RuntimeException e) {
            releaseQuietly(reserved);
            throw e;
        }

        Order saved;
        try {
            Order order = buildOrder(user, shippingAddress, cart, reserved);
            saved = tx.execute(status -> {
                Order o = orders.save(order);
                carts.deleteAll(cart);
                return o;
            });
        } catch (RuntimeException e) {
            releaseQuietly(reserved);
            throw e;
        }

        for (ReservationResponse r : reserved) {
            try {
                inventory.confirm(r.reservationId());
            } catch (RuntimeException e) {
                log.warn("Could not confirm reservation {} for order {}", r.reservationId(), saved.getId(), e);
            }
        }
        return saved;
    }

    public List<Order> getMyOrders(Long userId) {
        return orders.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Order> getAll() {
        return orders.findAllByOrderByCreatedAtDesc();
    }

    public Order getById(Long id) {
        return orders.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }

    public Order getForUser(AuthUser user, Long id) {
        Order o = getById(id);
        if (!"SUPER_ADMIN".equals(user.role()) && !o.getUserId().equals(user.id())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This is not your order");
        }
        return o;
    }

    public Order updateStatus(Long id, String status) {
        String s = status.trim().toUpperCase();
        if (!STATUSES.contains(s)) {
            throw new IllegalArgumentException("Status must be one of " + STATUSES);
        }
        Order o = getById(id);
        o.setStatus(s);
        return orders.save(o);
    }

    private Order buildOrder(AuthUser user, String shippingAddress, List<CartItem> cart,
                             List<ReservationResponse> reserved) {
        Order order = new Order();
        order.setUserId(user.id());
        order.setCustomerEmail(user.email());
        order.setShippingAddress(shippingAddress);
        order.setStatus("CONFIRMED");
        order.setCreatedAt(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < cart.size(); i++) {
            CartItem c = cart.get(i);
            ReservationResponse r = reserved.get(i);      // price comes from inventory, not from the cart
            BigDecimal line = r.unitPrice().multiply(BigDecimal.valueOf(c.getQuantity()));

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(r.productId());
            item.setProductName(r.productName());
            item.setSku(r.sku());
            item.setUnitPrice(r.unitPrice());
            item.setQuantity(c.getQuantity());
            item.setLineTotal(line);
            order.getItems().add(item);
            total = total.add(line);
        }
        order.setTotalPrice(total);
        return order;
    }

    private void releaseQuietly(List<ReservationResponse> reserved) {
        for (ReservationResponse r : reserved) {
            try {
                inventory.release(r.reservationId());
            } catch (RuntimeException e) {
                log.warn("Could not release reservation {}", r.reservationId(), e);
            }
        }
    }
}
