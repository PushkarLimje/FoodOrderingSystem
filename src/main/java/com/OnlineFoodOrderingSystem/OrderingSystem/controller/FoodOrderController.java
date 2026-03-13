package com.OnlineFoodOrderingSystem.OrderingSystem.controller;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order.OrderRequestDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order.OrderResponseDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.entity.EnumType.StatusType;
import com.OnlineFoodOrderingSystem.OrderingSystem.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class FoodOrderController {
    private final OrderService orderService;

    // 1. Place a new order (POST http://localhost:8081/api/v1/api/orders)
    // 1. Place a new order — username extracted from JWT, never from request body
    @PostMapping
    public ResponseEntity<OrderResponseDTO> placeOrder(
            @RequestBody OrderRequestDTO orderRequest,
            @AuthenticationPrincipal UserDetails userDetails) { // Fixed: inject JWT principal
        OrderResponseDTO response = orderService.placeOrder(orderRequest, userDetails.getUsername());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 2. Get details of a specific order
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    // 3. Get order history for the currently logged-in user (from JWT — not a URL param)
    // 3. Get all orders for a specific user (History)
    // Fixed: was /user/{userId} — userId in URL is a security risk
    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderResponseDTO>> getUserOrderHistory(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(orderService.getUserOrderHistory(userDetails.getUsername()));
    }

    // 4. Get all orders for a restaurant (Merchant view)
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<OrderResponseDTO>> getRestaurantOrders(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(orderService.getRestaurantOrders(restaurantId));
    }

    // 5. Update order status (PATCH /api/orders/5/status?status=PREPARING)
    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderResponseDTO> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam StatusType status,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, status, userDetails.getUsername()));
    }

    // 6. Cancel an order
    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long orderId) {
        orderService.cancelOrder(orderId);
        return ResponseEntity.noContent().build();
    }
}
