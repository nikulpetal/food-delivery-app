package com.fooddelivery.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
@Entity @Getter @Setter @Table(name="delivery_assignments")
public class DeliveryAssignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(optional = false) private Order order;
    @ManyToOne(optional = false) private DeliveryPerson deliveryPerson;
    private LocalDateTime assignedAt = LocalDateTime.now();
    private LocalDateTime deliveredAt;
}
