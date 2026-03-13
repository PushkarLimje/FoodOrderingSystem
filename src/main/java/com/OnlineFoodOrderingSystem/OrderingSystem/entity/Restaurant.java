package com.OnlineFoodOrderingSystem.OrderingSystem.entity;

import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "restaurants")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String address;      // Added to match mapper
    private String phoneNumber;  // Added to match mapper
    private String category;     // This maps to 'cuisineType' - decide on one name!

    @Column(length = 1000)
    private String imageUrl;
    private boolean isOpen;      // Added to match mapper
    private Double rating;

    // Added: links restaurant to its owner (OWNER role user)
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL)
    private List<MenuItem> menuItems;
}
