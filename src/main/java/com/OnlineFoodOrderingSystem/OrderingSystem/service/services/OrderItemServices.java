package com.OnlineFoodOrderingSystem.OrderingSystem.service.services;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order.OrderItemResponseDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.entity.OrderItem;
import com.OnlineFoodOrderingSystem.OrderingSystem.repository.OrderItemRepository;
import com.OnlineFoodOrderingSystem.OrderingSystem.service.OrderItemService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderItemServices implements OrderItemService {

    private final OrderItemRepository orderItemRepository;

    @Override
    public OrderItemResponseDTO getOrderItemById(Long orderItemId) {
        OrderItem item = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new RuntimeException("Order Item not found"));
        return convertToDTO(item);
    }

    @Override
    public List<OrderItemResponseDTO> getItemsByOrderId(Long orderId) {
        return orderItemRepository.findByOrderId(orderId).stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    public List<OrderItemResponseDTO> getMostOrderedItems() {

        return orderItemRepository.findTopItemsByQuantity(
                        PageRequest.of(0, 5)
                ).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        // 1. Fetch all order items from the database
//        List<OrderItem> allItems = orderItemRepository.findAll();
//
//        // 2. Group by MenuItem ID and sum the quantities
//        // This gives us: Map<MenuItem, TotalQuantity>
//        Map<MenuItem, Integer> counts = allItems.stream()
//                .collect(Collectors.groupingBy(
//                        OrderItem::getMenuItem,
//                        Collectors.summingInt(OrderItem::getQuantity)
//                ));
//
//        // 3. Sort by quantity (highest first) and take the top 5
//        return counts.entrySet().stream()
//                .sorted(Map.Entry.<MenuItem, Integer>comparingByValue().reversed())
//                .limit(5)
//                .map(entry -> {
//                    MenuItem item = entry.getKey();
//                    return OrderItemResponseDTO.builder()
//                            .menuItemId(item.getId())
//                            .menuItemName(item.getName())
//                            .quantity(entry.getValue()) // Total sold count
//                            .priceAtPurchase(item.getPrice()) // Current price
//                            .subTotal(item.getPrice() * entry.getValue())
//                            .build();
//                })
//                .collect(Collectors.toList());
    }

    @Override
    public Double calculateSubTotal(Long orderItemId) {
        // Fetch the specific item
        OrderItem item = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new RuntimeException("Order Item not found"));

        // Calculation: Price at the time of purchase * quantity
        return item.getPriceAtPurchase() * item.getQuantity();
    }

    public boolean isMenuItemInUse(Long menuItemId) {
        List<OrderItem> occurrences = orderItemRepository.findByMenuItemId(menuItemId);
        return !occurrences.isEmpty(); // Returns true if anyone has ever bought this
    }

    public List<OrderItemResponseDTO> getTrendingDishes() {
        // Uses the high-performance SQL query from the Repository
        return orderItemRepository.findTopSellingItems().stream()
                .limit(5)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Helper to map Entity to DTO
    private OrderItemResponseDTO convertToDTO(OrderItem item) {
        return OrderItemResponseDTO.builder()
                .menuItemId(item.getMenuItem().getId())
                .menuItemName(item.getMenuItem().getName())
                .quantity(item.getQuantity())
                .priceAtPurchase(item.getPriceAtPurchase())
                .subTotal(item.getPriceAtPurchase() * item.getQuantity())
                .build();
    }
}
