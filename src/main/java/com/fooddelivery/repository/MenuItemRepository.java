package com.fooddelivery.repository;
import com.fooddelivery.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.*;
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByRestaurantIdAndDeletedFalse(Long restaurantId);
    List<MenuItem> findByDeletedFalseAndRestaurantActiveTrue();
}
