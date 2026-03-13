package com.OnlineFoodOrderingSystem.OrderingSystem.service;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.restaurant.RestaurantRequestDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.restaurant.RestaurantResponseDTO;

import java.util.List;

public interface RestaurantService {

    // 1. Core Discovery (For Flutter Home Screen)
    List<RestaurantResponseDTO> getAllRestaurants();

    // 2. Search & Filter
    List<RestaurantResponseDTO> searchRestaurantsByName(String name);
    List<RestaurantResponseDTO> getRestaurantsByCategory(String category);

    // 3. Individual Profile
    RestaurantResponseDTO getRestaurantById(Long id);

    // 4. Admin/Owner Operations
    RestaurantResponseDTO createRestaurant(RestaurantRequestDTO request, String username);
    RestaurantResponseDTO updateRestaurant(Long id, RestaurantRequestDTO request, String username);

    // 5. Status Management
    void updateRestaurantStatus(Long id, boolean isOpen, String username);
    void deleteRestaurant(Long id, String username);

}
