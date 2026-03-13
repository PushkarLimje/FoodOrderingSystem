package com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order;

import lombok.Data;

@Data
public class OrderItemRequestDTO {
    private Long menuItemId; // Which dish?
    private Integer quantity; // How many?
}
