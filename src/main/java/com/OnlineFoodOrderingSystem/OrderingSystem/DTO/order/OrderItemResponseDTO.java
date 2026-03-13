package com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderItemResponseDTO {
    private Long menuItemId;
    private String menuItemName; // e.g., "Pepperoni Pizza"
    private Double priceAtPurchase; // Important: The price when they bought it
    private Integer quantity;
    private Double subTotal; // (priceAtPurchase * quantity)
}
