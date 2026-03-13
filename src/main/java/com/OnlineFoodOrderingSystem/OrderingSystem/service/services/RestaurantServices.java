package com.OnlineFoodOrderingSystem.OrderingSystem.service.services;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.restaurant.RestaurantRequestDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.restaurant.RestaurantResponseDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.entity.AppUser;
import com.OnlineFoodOrderingSystem.OrderingSystem.entity.Restaurant;
import com.OnlineFoodOrderingSystem.OrderingSystem.repository.AppUserRepository;
import com.OnlineFoodOrderingSystem.OrderingSystem.repository.RestaurantRepository;
import com.OnlineFoodOrderingSystem.OrderingSystem.service.RestaurantService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.*;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RestaurantServices implements RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final AppUserRepository userRepository;

    @Override
    public List<RestaurantResponseDTO> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<RestaurantResponseDTO> searchRestaurantsByName(String name) {
        return restaurantRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<RestaurantResponseDTO> getRestaurantsByCategory(String category) {
        return restaurantRepository.findByCategoryIgnoreCase(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public RestaurantResponseDTO getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found with id: " + id));
        return convertToDTO(restaurant);
    }

    @Override
    public RestaurantResponseDTO createRestaurant(RestaurantRequestDTO request, String username) {

        AppUser owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Restaurant restaurant = Restaurant.builder()
                .name(request.getName())
                .address(request.getAddress())
                .phoneNumber(request.getPhoneNumber())
                .category(request.getCategory())
                .imageUrl(request.getImageUrl())
                .isOpen(true) // Default to open
                .owner(owner)
                .build();

        return convertToDTO(restaurantRepository.save(restaurant));
    }

    @Override
    public RestaurantResponseDTO updateRestaurant(Long id, RestaurantRequestDTO request, String username) {
        // 1. Fetch the existing record
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Update Failed: Restaurant with ID " + id + " not found"));

        verifyOwnership(restaurant, username);

        // 2. Map fields from DTO to Entity
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhoneNumber(request.getPhoneNumber()); // Don't forget this!
        restaurant.setCategory(request.getCategory());
        restaurant.setImageUrl(request.getImageUrl());

        // Note: Usually, we don't update 'menuItems' or 'id' here.

        // 3. Save and map back to Response DTO
        Restaurant updatedRestaurant = restaurantRepository.save(restaurant);
        return convertToDTO(updatedRestaurant);
    }

    @Override
    public void updateRestaurantStatus(Long id, boolean isOpen, String username) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        verifyOwnership(restaurant, username);

        restaurant.setOpen(isOpen);
        restaurantRepository.save(restaurant);
    }

    @Override
    public void deleteRestaurant(Long id, String username) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        verifyOwnership(restaurant, username);

        restaurantRepository.deleteById(id);
    }

    // --- Mapper: Entity to DTO ---
    private RestaurantResponseDTO convertToDTO(Restaurant restaurant) {
        return RestaurantResponseDTO.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .address(restaurant.getAddress())
                .phoneNumber(restaurant.getPhoneNumber())
                .category(restaurant.getCategory())
                .imageUrl(restaurant.getImageUrl())
                .isOpen(restaurant.isOpen())
                .rating(restaurant.getRating())
                .build();
    }

    private void verifyOwnership(Restaurant restaurant, String username) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRole().equals("ADMIN");
        boolean isOwner = restaurant.getOwner() != null &&
                restaurant.getOwner().getUsername().equals(username);

        if (!isAdmin && !isOwner) {
            throw new RuntimeException("You are not authorized to modify this restaurant");
        }
    }

}
