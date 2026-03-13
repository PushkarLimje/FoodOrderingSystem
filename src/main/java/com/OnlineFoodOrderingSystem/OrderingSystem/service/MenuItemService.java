package com.OnlineFoodOrderingSystem.OrderingSystem.service;

import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.menu.MenuItemRequestDto;
import com.OnlineFoodOrderingSystem.OrderingSystem.DTO.menu.MenuItemResponseDTO;

import java.util.*;

public interface MenuItemService {

    MenuItemResponseDTO createMenuItem(Long restaurantId, MenuItemRequestDto item, String username);

    MenuItemResponseDTO getItemById(Long itemId);

    List<MenuItemResponseDTO> getMenuItemsByRestaurant(Long restaurantId);

    MenuItemResponseDTO updateMenuItem(Long itemId, MenuItemRequestDto item, String username);

    void deactivateMenuItem(Long itemId, String username);
}
