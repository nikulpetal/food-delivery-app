package com.fooddelivery.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
@Entity @Getter @Setter @Table(name="reviews")
public class Review {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private User user;
    @ManyToOne(optional = false) private Restaurant restaurant;
    private int rating;
    @Column(length = 1000) private String comment;
    private LocalDateTime createdAt = LocalDateTime.now();
}
