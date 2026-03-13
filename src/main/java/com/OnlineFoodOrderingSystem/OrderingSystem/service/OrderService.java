package com.OnlineFoodOrderingSystem.OrderingSystem.service;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order.OrderRequestDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order.OrderResponseDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.entity.EnumType.StatusType;

import java.util.List;

public interface OrderService {
    // 1. The main action: Placing an order from Flutter
    OrderResponseDTO placeOrder(OrderRequestDTO orderRequest, String username);

    OrderResponseDTO getOrderById(Long orderId);

    // History fetched by username (from JWT) instead of a user-supplied userId
    List<OrderResponseDTO> getUserOrderHistory(String username);

    List<OrderResponseDTO> getRestaurantOrders(Long restaurantId);

    OrderResponseDTO updateOrderStatus(Long orderId, StatusType status, String username);

    void cancelOrder(Long orderId);
}
