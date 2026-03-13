package com.OnlineFoodOrderingSystem.OrderingSystem.service.services;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.menu.MenuItemRequestDto;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.menu.MenuItemResponseDTO;
import com.OnlineFoodOrderingSystem.OrderingSystem.entity.*;
import com.OnlineFoodOrderingSystem.OrderingSystem.repository.*;
import com.OnlineFoodOrderingSystem.OrderingSystem.service.MenuItemService;
import jakarta.transaction.Transactional;
import lombok.*;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.*;

@RequiredArgsConstructor
@Service
@Transactional
public class MenuItemSevices implements MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final AppUserRepository userRepository;

    private MenuItemResponseDTO convertToDTO(MenuItem item) {
        return MenuItemResponseDTO.builder()
                .id(item.getId())
                .name(item.getName())
                .price(item.getPrice())
                .description(item.getDescription())
                .restaurantId(item.getRestaurant().getId()) // Extracting only the ID
                .build();
    }

    @Override
    public MenuItemResponseDTO createMenuItem(Long restaurantId, MenuItemRequestDto itemDto, String username) {
        // 1. Find the restaurant first
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        // Only the restaurant owner or ADMIN can add items
        verifyOwnership(restaurant, username);

        // 2. Convert DTO to Entity
        MenuItem item = new MenuItem();
        item.setName(itemDto.getName());
        item.setPrice(itemDto.getPrice());
        item.setDescription(itemDto.getDescription());
        item.setRestaurant(restaurant);

        // 3. Save to MySQL
        MenuItem savedItem = menuItemRepository.save(item);

        // 4. Return as DTO
        return convertToDTO(savedItem);
    }

    @Override
    public MenuItemResponseDTO getItemById(Long itemId) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));
        return convertToDTO(item);
    }

    @Override
    public List<MenuItemResponseDTO> getMenuItemsByRestaurant(Long restaurantId) {
        return menuItemRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MenuItemResponseDTO updateMenuItem(Long itemId, MenuItemRequestDto itemDto, String username) {
        MenuItem existingItem = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        // Only the restaurant owner or ADMIN can update items
        verifyOwnership(existingItem.getRestaurant(), username);

        existingItem.setName(itemDto.getName());
        existingItem.setPrice(itemDto.getPrice());
        existingItem.setDescription(itemDto.getDescription());

        MenuItem updatedItem = menuItemRepository.save(existingItem);
        return convertToDTO(updatedItem);
    }

    // Checks if logged-in user owns the restaurant OR is an ADMIN
    private void verifyOwnership(Restaurant restaurant, String username) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isAdmin = user.getRole().equals("ADMIN");
        boolean isOwner = restaurant.getOwner() != null &&
                restaurant.getOwner().getUsername().equals(username);

        if (!isAdmin && !isOwner) {
            throw new RuntimeException("You are not authorized to modify this restaurant's menu");
        }
    }


    @Override
    public void deactivateMenuItem(Long itemId, String username) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        // Only the restaurant owner or ADMIN can deactivate items
        verifyOwnership(item.getRestaurant(), username);

        // Or if you simply delete it:
        item.setActive(false);
        menuItemRepository.delete(item);
    }
}
