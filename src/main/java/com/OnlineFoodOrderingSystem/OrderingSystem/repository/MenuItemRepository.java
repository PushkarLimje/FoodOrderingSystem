package com.OnlineFoodOrderingSystem.OrderingSystem.repository;

import com.OnlineFoodOrderingSystem.OrderingSystem.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
  List<MenuItem> findByRestaurantId(Long restaurantId);
}