package com.OnlineFoodOrderingSystem.OrderingSystem.entity;

import com.OnlineFoodOrderingSystem.OrderingSystem.entity.EnumType.StatusType;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
// Fixed: removed @Builder and @AllArgsConstructor — Lombok @Builder conflicts with
// @AllArgsConstructor/@NoArgsConstructor. Use setters to build FoodOrder (as OrderServices already does).
public class FoodOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonBackReference
    @JoinColumn(name = "user_id")
    private AppUser appUser;

    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    private Double totalAmount;

    @Enumerated(EnumType.STRING)
    private StatusType status; // PENDING, DELIVERED, etc.

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
