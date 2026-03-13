package com.OnlineFoodOrderingSystem.OrderingSystem.repository;

import com.OnlineFoodOrderingSystem.OrderingSystem.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.PageRequest;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // 1. Find all items belonging to a specific Order
    // This matches the "private FoodOrder order" field in your OrderItem entity
    List<OrderItem> findByOrderId(Long orderId);

    // 2. Find all items by MenuItem ID (useful for analytics)
    List<OrderItem> findByMenuItemId(Long menuItemId);

    // 3. Advanced: Get top 5 most ordered items directly from SQL
    // This is more efficient than the Java Stream approach for large datasets
    @Query("SELECT oi FROM OrderItem oi GROUP BY oi.menuItem ORDER BY SUM(oi.quantity) DESC")
    List<OrderItem> findTopSellingItems();

    @Query("SELECT oi FROM OrderItem oi GROUP BY oi.menuItem ORDER BY SUM(oi.quantity) DESC")
    List<OrderItem> findTopItemsByQuantity(PageRequest  pageable);

}