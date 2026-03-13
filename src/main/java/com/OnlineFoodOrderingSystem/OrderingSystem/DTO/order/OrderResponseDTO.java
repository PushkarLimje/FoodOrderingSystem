package com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order;

import lombok.Builder;
import lombok.Data;

import java.time.*;
import java.util.List;
@Data
@Builder
public class OrderResponseDTO {
    private Long orderId;
    private String status;
    private Double totalAmount;
    private String userName;
    private String restaurantName;
    private List<OrderItemResponseDTO> items;
    private LocalDateTime createdAt;
}
