package com.fooddelivery.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
@Entity @Getter @Setter @Table(name="restaurants")
public class Restaurant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotBlank private String name;
    @Size(max = 255) private String description;
    private String imageUrl;
    private double rating;
    @NotBlank private String cuisine;
    @NotBlank private String address;
    private String phone;
    private boolean active = true;
}
