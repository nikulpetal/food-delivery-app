package com.fooddelivery.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
@Entity(name = "FoodOrder") @Getter @Setter @Table(name="orders")
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private User user;
    @ManyToOne(optional = false) private Restaurant restaurant;
    private LocalDateTime orderDate = LocalDateTime.now();
    private BigDecimal totalAmount;
    private String status = "PLACED";
    private String deliveryAddress, paymentMethod;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL) private List<OrderItem> items = new ArrayList<>();
}
