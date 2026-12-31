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
public class ReviewService {
    private final ReviewRepository reviews;
    private final RestaurantRepository restaurants;
    private final UserRepository users;

    public void add(String username, Long restaurantId, int rating, String comment) {
        User user = users.lockByUsername(username).orElseThrow();
        Restaurant r = restaurants.findById(restaurantId).orElseThrow();
        if (rating < 1 || rating > 5 || comment.isBlank() || comment.length() > 1000)
            throw new IllegalArgumentException("Give a rating from 1 to 5 and a short comment.");
        if (reviews.existsByRestaurantIdAndUserUsername(restaurantId, username))
            throw new IllegalStateException("You have already reviewed this restaurant.");
        Review v = new Review();
        v.setUser(user); v.setRestaurant(r); v.setRating(rating); v.setComment(comment.trim());
        reviews.save(v);
        double avg = reviews.findByRestaurantIdOrderByCreatedAtDesc(restaurantId).stream()
                .mapToInt(Review::getRating).average().orElse(0);
        r.setRating(Math.round(avg * 10) / 10.0);
    }
}
