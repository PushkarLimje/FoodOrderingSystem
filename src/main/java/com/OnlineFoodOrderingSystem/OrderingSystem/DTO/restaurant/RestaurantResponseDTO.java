package com.OnlineFoodOrderingSystem.OrderingSystem.DTO.restaurant;

import lombok.*;

@Data
@Builder
public class RestaurantResponseDTO {
    private Long id;
    private String name;
    private String address;
    private String phoneNumber;
    private String category; // e.g., "Italian", "Fast Food"
    private String imageUrl;
    private boolean isOpen;
    private Double rating;
}
