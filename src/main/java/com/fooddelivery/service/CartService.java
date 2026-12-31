package com.fooddelivery.service;
import com.fooddelivery.entity.*;
import com.fooddelivery.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
@Service @RequiredArgsConstructor @Transactional
public class CartService {
    private final CartItemRepository carts;
    private final MenuItemRepository menu;
    private final UserRepository users;

    public List<CartItem> items(String username) { return carts.findByUserUsername(username); }

    public static BigDecimal total(List<CartItem> items) {
        return items.stream().map(c -> c.getMenuItem().getPrice().multiply(BigDecimal.valueOf(c.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static boolean orderable(MenuItem m) {
        return !m.isDeleted() && m.isAvailable() && m.getRestaurant().isActive();
    }

    public void add(String username, Long menuItemId) {
        User user = users.lockByUsername(username).orElseThrow();
        MenuItem m = menu.findById(menuItemId).orElseThrow(() -> new IllegalArgumentException("Item not found."));
        if (!orderable(m)) throw new IllegalStateException("This item is not available.");
        List<CartItem> items = items(username);
        if (items.stream().anyMatch(c -> !c.getRestaurant().getId().equals(m.getRestaurant().getId())))
            throw new IllegalStateException("Your cart has food from another restaurant. Empty it first.");
        CartItem c = items.stream().filter(i -> i.getMenuItem().getId().equals(menuItemId)).findFirst().orElseGet(() -> {
            CartItem n = new CartItem();
            n.setUser(user); n.setMenuItem(m); n.setRestaurant(m.getRestaurant());
            return n;
        });
        c.setQuantity(Math.min(20, c.getQuantity() + 1));
        carts.save(c);
    }

    /** quantity 0 removes the item. */
    public void update(String username, Long id, int quantity) {
        CartItem c = items(username).stream().filter(i -> i.getId().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found."));
        if (quantity <= 0) carts.delete(c);
        else c.setQuantity(Math.min(20, quantity));
    }
}
