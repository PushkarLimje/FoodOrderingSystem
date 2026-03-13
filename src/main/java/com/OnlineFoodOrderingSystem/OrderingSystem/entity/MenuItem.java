package com.OnlineFoodOrderingSystem.OrderingSystem.entity;

import jakarta.persistence.*;
import lombok.*;

import lombok.Setter;

@Entity
@Table(name = "menu_items")
@Getter
@Setter
@AllArgsConstructor // Fixed: was commented out — JPA proxies and mappers need these
@NoArgsConstructor
public class MenuItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Double price;
    private String description;

    // Fixed: added isActive for soft-delete support used in deactivateMenuItem()
    @Column(nullable = false)
    private boolean isActive = true;

    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

}
