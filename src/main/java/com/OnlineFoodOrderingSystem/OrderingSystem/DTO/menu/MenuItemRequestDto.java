package com.OnlineFoodOrderingSystem.OrderingSystem.DTO.menu;

import lombok.Data;

@Data
public class MenuItemRequestDto {
    private String name;
    private Double price;
    private String description;
    // restaurantId is usually passed in the URL path,
    // but you can include it here if preferred.
}
