package com.OnlineFoodOrderingSystem.OrderingSystem.repository;

import com.OnlineFoodOrderingSystem.OrderingSystem.entity.FoodOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.order.OrderResponseDTO;

import java.util.List;

public interface OrderRepository extends JpaRepository<FoodOrder, Long> {
    // Returns all orders for a specific user
//    List<FoodOrder> findByAppUserId(Long userId);

    // Returns all orders for a specific restaurant
    List<FoodOrder> findByRestaurantId(Long restaurantId);

    List<FoodOrder> findByAppUserUsername(String username);
}