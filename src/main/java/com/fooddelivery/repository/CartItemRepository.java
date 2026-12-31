package com.fooddelivery.repository;
import com.fooddelivery.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.*;
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserUsername(String username);
    void deleteByMenuItemId(Long menuItemId);
    void deleteByRestaurantId(Long restaurantId);
}
