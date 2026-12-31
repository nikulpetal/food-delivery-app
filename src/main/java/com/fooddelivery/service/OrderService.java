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
public class OrderService {
    public static final List<String> STEPS = List.of("PLACED", "PREPARING", "OUT_FOR_DELIVERY", "DELIVERED");
    private final OrderRepository orders;
    private final CartItemRepository carts;
    private final UserRepository users;
    private final DeliveryPersonRepository persons;
    private final DeliveryAssignmentRepository assignments;

    public Order place(String username, String address, String method) {
        User user = users.lockByUsername(username).orElseThrow();
        List<CartItem> items = carts.findByUserUsername(username);
        if (items.isEmpty()) throw new IllegalStateException("Your cart is empty.");
        if (items.stream().anyMatch(c -> !CartService.orderable(c.getMenuItem())))
            throw new IllegalStateException("An item in your cart is no longer available. Remove it and try again.");
        if (address.isBlank() || address.length() > 255 || !List.of("COD", "UPI", "CARD").contains(method))
            throw new IllegalArgumentException("Enter a valid address and payment method.");
        Order o = new Order();
        o.setUser(user);
        o.setRestaurant(items.get(0).getRestaurant());
        o.setDeliveryAddress(address.trim());
        o.setPaymentMethod(method);
        o.setTotalAmount(CartService.total(items));
        for (CartItem c : items) {
            OrderItem i = new OrderItem();
            i.setOrder(o); i.setMenuItem(c.getMenuItem()); i.setQuantity(c.getQuantity());
            i.setPrice(c.getMenuItem().getPrice());
            o.getItems().add(i);
        }
        carts.deleteAll(items);
        return orders.save(o);
    }

    public Order get(Long id, String username) {
        Order o = orders.findById(id).orElseThrow(() -> new IllegalArgumentException("Order not found."));
        boolean admin = users.findByUsername(username).orElseThrow().getRole() == User.Role.ADMIN;
        if (!admin && !o.getUser().getUsername().equals(username)) throw new IllegalArgumentException("Order not found.");
        return o;
    }

    public void assign(Long orderId, Long personId) {
        Order o = orders.findById(orderId).orElseThrow();
        DeliveryPerson p = persons.lockById(personId).orElseThrow();
        if (assignments.findByOrderId(orderId).isPresent() || "DELIVERED".equals(o.getStatus()) || !p.isAvailable())
            throw new IllegalStateException("This delivery person cannot be assigned.");
        DeliveryAssignment a = new DeliveryAssignment();
        a.setOrder(o); a.setDeliveryPerson(p);
        assignments.save(a);
        p.setAvailable(false);
    }

    /** Moves an order one step forward. */
    public void advance(Long orderId) {
        Order o = orders.findById(orderId).orElseThrow();
        int next = STEPS.indexOf(o.getStatus()) + 1;
        if (next >= STEPS.size()) return;
        var a = assignments.findByOrderId(orderId);
        if (next >= 2 && a.isEmpty()) throw new IllegalStateException("Assign a delivery person first.");
        o.setStatus(STEPS.get(next));
        if ("DELIVERED".equals(o.getStatus())) {
            a.get().setDeliveredAt(LocalDateTime.now());
            a.get().getDeliveryPerson().setAvailable(true);
        }
    }
}
