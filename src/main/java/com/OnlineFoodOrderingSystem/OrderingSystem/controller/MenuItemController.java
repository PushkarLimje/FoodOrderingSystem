package com.OnlineFoodOrderingSystem.OrderingSystem.controller;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.menu.MenuItemRequestDto;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.menu.MenuItemResponseDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.service.MenuItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RequiredArgsConstructor
@RequestMapping("/api/menu-items")
@RestController
public class MenuItemController {

    private final MenuItemService menuItemService;

    // 1. Add a new menu item to a restaurant
    @PostMapping("/restaurant/{restaurantId}")
    public ResponseEntity<MenuItemResponseDTO> createMenuItem(
            @PathVariable Long restaurantId,
            @RequestBody MenuItemRequestDto itemDto,
            @AuthenticationPrincipal UserDetails userDetails) {
        return new ResponseEntity<>(
                menuItemService.createMenuItem(restaurantId, itemDto, userDetails.getUsername()),
                HttpStatus.CREATED);
    }

    // 2. Get a single dish by ID
    @GetMapping("/{itemId}")
    public ResponseEntity<MenuItemResponseDTO> getItemById(@PathVariable Long itemId) {
        return ResponseEntity.ok(menuItemService.getItemById(itemId));
    }

    // 3. Get all dishes for a specific restaurant (Essential for Flutter Menu Screen)
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<MenuItemResponseDTO>> getMenuItemsByRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(menuItemService.getMenuItemsByRestaurant(restaurantId));
    }

    // 4. Update dish details (price, description, etc.)
    @PutMapping("/{itemId}")
    public ResponseEntity<MenuItemResponseDTO> updateMenuItem(
            @PathVariable Long itemId,
            @RequestBody MenuItemRequestDto itemDto,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(menuItemService.updateMenuItem(itemId, itemDto, userDetails.getUsername()));
    }

    // 5. Delete a dish
    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable Long itemId,@AuthenticationPrincipal UserDetails userDetails) {
        menuItemService.deactivateMenuItem(itemId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

}
