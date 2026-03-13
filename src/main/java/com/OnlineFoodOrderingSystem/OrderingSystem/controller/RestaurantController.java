package com.OnlineFoodOrderingSystem.OrderingSystem.controller;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.restaurant.RestaurantRequestDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.restaurant.RestaurantResponseDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/restaurants")
@CrossOrigin(origins = "*") // Allows Flutter apps (Web/Mobile) to connect without CORS issues
public class RestaurantController {
    private final RestaurantService restaurantService;

    // 1. Get all restaurants (Home Screen)
    @GetMapping
    public ResponseEntity<List<RestaurantResponseDTO>> getAllRestaurants() {
        return ResponseEntity.ok(restaurantService.getAllRestaurants());
    }

    // 2. Search by name (Search Bar)
    @GetMapping("/search")
    public ResponseEntity<List<RestaurantResponseDTO>> searchRestaurants(@RequestParam String name) {
        return ResponseEntity.ok(restaurantService.searchRestaurantsByName(name));
    }

    // 3. Filter by category (Category Icons)
    @GetMapping("/category/{category}")
    public ResponseEntity<List<RestaurantResponseDTO>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(restaurantService.getRestaurantsByCategory(category));
    }

    // 4. Get specific restaurant details
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponseDTO> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }

    // 5. Create a new restaurant (Admin Panel)
    @PostMapping
    public ResponseEntity<RestaurantResponseDTO> createRestaurant(
            @RequestBody RestaurantRequestDTO request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return new ResponseEntity<>(restaurantService.createRestaurant(request, userDetails.getUsername()), HttpStatus.CREATED);
    }

    // 6. Update restaurant profile
    @PutMapping("/{id}")
    public ResponseEntity<RestaurantResponseDTO> updateRestaurant(
            @PathVariable Long id,
            @RequestBody RestaurantRequestDTO request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(restaurantService.updateRestaurant(id, request, userDetails.getUsername()));
    }

    // 7. Toggle Open/Closed status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(
            @PathVariable Long id,
            @RequestParam boolean isOpen,
            @AuthenticationPrincipal UserDetails userDetails) {
        restaurantService.updateRestaurantStatus(id, isOpen, userDetails.getUsername());
        return ResponseEntity.accepted().build();
    }

    // Fixed: deleteRestaurant was in the service but had no controller endpoint
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurant(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        restaurantService.deleteRestaurant(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
