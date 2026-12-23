package com.tomato.restaurant.service;

import com.tomato.auth.entity.Role;
import com.tomato.auth.entity.User;
import com.tomato.exceptions.AccessDeniedException;
import com.tomato.restaurant.dto.CreateMenuItemRequest;
import com.tomato.restaurant.dto.MenuItemResponse;
import com.tomato.restaurant.entity.MenuItem;
import com.tomato.restaurant.entity.Restaurant;
import com.tomato.restaurant.repository.MenuItemRepository;
import com.tomato.restaurant.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuItemService {
    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    public MenuItemService(MenuItemRepository menuItemRepository, RestaurantRepository restaurantRepository){
        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public MenuItemResponse createMenuItem(CreateMenuItemRequest request, User user){
        if(user.getRole() != Role.RESTAURANT){
            throw new AccessDeniedException("Only restaurant users can create menu items");
        }

        Restaurant restaurant = restaurantRepository.findByUserId(user.getId());
        if(restaurant == null){
            throw new RuntimeException("Restaurant profile not found");
        }

        MenuItem menuItem = new MenuItem();
        menuItem.setName(request.getName());
        menuItem.setDescription(request.getDescription());
        menuItem.setPrice(request.getPrice());
        menuItem.setRestaurant(restaurant);

        menuItemRepository.save(menuItem);

        return new MenuItemResponse(
                menuItem.getName(),
                menuItem.getDescription(),
                menuItem.getPrice(),
                menuItem.isAvailable()
        );
    }

    public List<MenuItemResponse> getRestaurantMenu(long restaurantId){


        List<MenuItem> menuItems = menuItemRepository.findAllMenuItemsByRestId(restaurantId);

        return menuItems.stream().map(menuItem -> {
            return new MenuItemResponse(
                    menuItem.getName(),
                    menuItem.getDescription(),
                    menuItem.getPrice(),
                    menuItem.isAvailable()
            );
        }).toList();
    }
}
