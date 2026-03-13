package com.OnlineFoodOrderingSystem.OrderingSystem.service;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order.OrderItemResponseDTO;

import java.util.List;

public interface OrderItemService {
    // 1. Fetch a specific item from a past order
    OrderItemResponseDTO getOrderItemById(Long orderItemId);

    // 2. Fetch all items for a specific order (Receipt Details)
    List<OrderItemResponseDTO> getItemsByOrderId(Long orderId);

    // 3. Analytical: Get the most ordered items (Best Sellers)
    List<OrderItemResponseDTO> getMostOrderedItems();

    // 4. Calculate subtotal for an item (Price * Quantity)
    Double calculateSubTotal(Long orderItemId);

    boolean isMenuItemInUse(Long menuItemId);

    public List<OrderItemResponseDTO> getTrendingDishes();
}
