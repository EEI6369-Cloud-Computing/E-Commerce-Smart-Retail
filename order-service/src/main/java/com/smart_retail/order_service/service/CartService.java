package com.smart_retail.order_service.service;

import com.smart_retail.order_service.client.InventoryClient;
import com.smart_retail.order_service.dto.Dtos.ProductResponse;
import com.smart_retail.order_service.exception.InsufficientStockException;
import com.smart_retail.order_service.exception.ResourceNotFoundException;
import com.smart_retail.order_service.model.CartItem;
import com.smart_retail.order_service.repository.CartItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    private final CartItemRepository carts;
    private final InventoryClient inventory;

    public CartService(CartItemRepository carts, InventoryClient inventory) {
        this.carts = carts;
        this.inventory = inventory;
    }

    public List<CartItem> getCart(Long userId) {
        return carts.findByUserIdOrderByIdAsc(userId);
    }

    public List<CartItem> add(Long userId, Long productId, int quantity) {
        ProductResponse p = inventory.getProduct(productId);
        CartItem item = carts.findByUserIdAndProductId(userId, productId).orElseGet(() -> {
            CartItem c = new CartItem();
            c.setUserId(userId);
            c.setProductId(productId);
            c.setQuantity(0);
            return c;
        });
        save(item, p, item.getQuantity() + quantity);
        return getCart(userId);
    }

    public List<CartItem> updateQuantity(Long userId, Long productId, int quantity) {
        CartItem item = carts.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new ResourceNotFoundException("That item is not in your cart"));
        save(item, inventory.getProduct(productId), quantity);
        return getCart(userId);
    }

    public List<CartItem> remove(Long userId, Long productId) {
        carts.findByUserIdAndProductId(userId, productId).ifPresent(carts::delete);
        return getCart(userId);
    }

    private void save(CartItem item, ProductResponse p, int quantity) {
        if (quantity > p.stockQuantity()) {
            throw new InsufficientStockException("Only " + p.stockQuantity() + " left for " + p.name());
        }
        item.setQuantity(quantity);
        item.setProductName(p.name());
        item.setSku(p.sku());
        item.setUnitPrice(p.price());
        carts.save(item);
    }
}
