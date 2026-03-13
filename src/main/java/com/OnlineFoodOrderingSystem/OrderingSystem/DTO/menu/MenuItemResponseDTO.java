package com.OnlineFoodOrderingSystem.OrderingSystem.DTO.menu;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MenuItemResponseDTO {
    private Long id;
    private String name;
    private Double price;
    private String description;
    private Long restaurantId; // Flattened for simplicity
}
