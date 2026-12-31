package com.fooddelivery.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
@Entity @Getter @Setter @Table(name="delivery_persons")
public class DeliveryPerson {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String name, phone, vehicleType;
    private boolean isAvailable = true;
}
