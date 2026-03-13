package com.OnlineFoodOrderingSystem.OrderingSystem.service.services;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order.OrderItemRequestDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order.OrderItemResponseDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order.OrderRequestDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order.OrderResponseDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.entity.*;
import com.OnlineFoodOrderingSystem.OrderingSystem.entity.EnumType.StatusType;
import com.OnlineFoodOrderingSystem.OrderingSystem.repository.*;
import com.OnlineFoodOrderingSystem.OrderingSystem.service.OrderService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional  // Vital! If saving items fails, the order is rolled back.
public class OrderServices implements OrderService {

    private final OrderRepository orderRepository;
    private final AppUserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    @Override
    public OrderResponseDTO placeOrder(OrderRequestDTO orderRequest, String username) {
        // 1. Fetch User and Restaurant
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Fetch Restaurant
        Restaurant restaurant = restaurantRepository.findById(orderRequest.getRestaurantId())
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        // 3. Initialize FoodOrder
        FoodOrder order = new FoodOrder();
        order.setAppUser(user);
        order.setRestaurant(restaurant);         // Fixed: was fetched but never linked to the order
        order.setStatus(StatusType.PENDING);

        // 4. Process items and calculate total
        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0.0;

        for (OrderItemRequestDTO itemDto : orderRequest.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemDto.getMenuItemId())
                    .orElseThrow(() -> new RuntimeException("Menu item not found: " + itemDto.getMenuItemId()));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(itemDto.getQuantity());
            orderItem.setPriceAtPurchase(menuItem.getPrice()); // Snapshot of price

            totalAmount += menuItem.getPrice() * itemDto.getQuantity();
            orderItems.add(orderItem);
        }

        order.setTotalAmount(totalAmount);
        order.setItems(orderItems);

        // 5. Save and return mapped DTO
        FoodOrder savedOrder = orderRepository.save(order);
        return convertToResponseDTO(savedOrder);
    }

    @Override
    public OrderResponseDTO getOrderById(Long orderId) {
        FoodOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return convertToResponseDTO(order);
    }

    @Override
    public List<OrderResponseDTO> getUserOrderHistory(String username) {
        // Fixed: now uses username (from JWT) instead of a user-supplied userId
        return orderRepository.findByAppUserUsername(username).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderResponseDTO> getRestaurantOrders(Long restaurantId) {
        // Assumes your FoodOrder entity has a 'restaurant' field
        return orderRepository.findByRestaurantId(restaurantId).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponseDTO updateOrderStatus(Long orderId, StatusType status, String username) {
        FoodOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Verify the logged-in user owns the restaurant OR is ADMIN
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRole().equals("ADMIN");
        boolean isOwner = order.getRestaurant().getOwner() != null &&
                order.getRestaurant().getOwner().getUsername().equals(username);

        if (!isAdmin && !isOwner) {
            throw new RuntimeException("You are not authorized to update this order's status");
        }

        order.setStatus(status);
        return convertToResponseDTO(orderRepository.save(order));
    }

    @Override
    public void cancelOrder(Long orderId) {
        // In a real app, you'd check if the status is still 'PENDING' before allowing cancel
//        orderRepository.deleteById(orderId);
        FoodOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != StatusType.PENDING) {
            throw new RuntimeException("Only PENDING orders can be cancelled");
        }
        orderRepository.deleteById(orderId);
    }

    // --- Mapper: FoodOrder Entity -> OrderResponseDTO ---
    private OrderResponseDTO convertToResponseDTO(FoodOrder order) {
        List<OrderItemResponseDTO> items = order.getItems().stream()
                .map(item -> OrderItemResponseDTO.builder()
                        .menuItemId(item.getMenuItem().getId())
                        .menuItemName(item.getMenuItem().getName())
                        .quantity(item.getQuantity())
                        .priceAtPurchase(item.getPriceAtPurchase())
                        .subTotal(item.getPriceAtPurchase() * item.getQuantity())
                        .build())
                .collect(Collectors.toList());

        return OrderResponseDTO.builder()
                .orderId(order.getId())
                .userName(order.getAppUser().getUsername())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .createdAt(order.getCreatedAt())
                .items(items)
                .build();
    }
}
