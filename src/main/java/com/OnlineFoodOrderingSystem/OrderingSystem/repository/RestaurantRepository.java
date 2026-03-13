package com.OnlineFoodOrderingSystem.OrderingSystem.repository;

import com.OnlineFoodOrderingSystem.OrderingSystem.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Arrays;
import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByNameContainingIgnoreCase(String name);

    List<Restaurant> findByCategoryIgnoreCase(String category);
}