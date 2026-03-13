package com.OnlineFoodOrderingSystem.OrderingSystem.controller;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order.OrderItemResponseDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.service.OrderItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/order-items")
@RequiredArgsConstructor
public class OrderItemController {
    private final OrderItemService orderItemService;

    // 1. Get a specific line item by its ID
    @GetMapping("/{orderItemId}")
    public ResponseEntity<OrderItemResponseDTO> getOrderItemById(@PathVariable Long orderItemId) {
        return ResponseEntity.ok(orderItemService.getOrderItemById(orderItemId));
    }

    // 2. Get all items belonging to a specific Order (Receipt Details)
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<OrderItemResponseDTO>> getItemsByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderItemService.getItemsByOrderId(orderId));
    }

    // 3. Get Top 5 Trending/Most Ordered Items (For Flutter Home Screen)
    @GetMapping("/trending")
    public ResponseEntity<List<OrderItemResponseDTO>> getMostOrderedItems() {
        return ResponseEntity.ok(orderItemService.getMostOrderedItems());
    }

    // 4. Calculate subtotal for a specific item
    @GetMapping("/{orderItemId}/subtotal")
    public ResponseEntity<Double> getSubTotal(@PathVariable Long orderItemId) {
        return ResponseEntity.ok(orderItemService.calculateSubTotal(orderItemId));
    }
}
