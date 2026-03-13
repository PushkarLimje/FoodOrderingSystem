package com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order;

import lombok.Data;

import java.util.List;

@Data
public class OrderRequestDTO {
    // userId is intentionally removed — it must be extracted from the
    // authenticated JWT principal in the service layer, not trusted from the request body.
    // Accepting userId from the client would allow users to place orders on behalf of others.

    //    private Long userId;
    private Long restaurantId;
    private List<OrderItemRequestDTO> items; // List of {menuItemId, quantity}
}
