package com.OnlineFoodOrderingSystem.OrderingSystem.DTO.restaurant;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestaurantRequestDTO {
    private String name;
    private String address;
    private String phoneNumber;
    private String category; // e.g., "Italian", "Fast Food", "Vegan"
    private String imageUrl; // URL to the restaurant's display logo/banner
    private String description;
}
