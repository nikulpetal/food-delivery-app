package com.fooddelivery.repository;
import com.fooddelivery.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.*;
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    @Query("select r from Restaurant r where r.active = true and (:q = '' or lower(r.name) like lower(concat('%', :q, '%'))) and (:cuisine = '' or r.cuisine = :cuisine) order by r.rating desc")
    List<Restaurant> search(String q, String cuisine);
    @Query("select distinct r.cuisine from Restaurant r where r.active = true order by r.cuisine")
    List<String> cuisines();
    List<Restaurant> findByActiveTrue();
}
