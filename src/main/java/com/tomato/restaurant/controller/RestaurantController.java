package com.tomato.restaurant.controller;

import com.tomato.auth.entity.User;
import com.tomato.restaurant.dto.CreateRestaurantRequest;
import com.tomato.restaurant.dto.MenuItemResponse;
import com.tomato.restaurant.dto.RestaurantResponse;
import com.tomato.restaurant.service.MenuItemService;
import com.tomato.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    private final RestaurantService restaurantService;
    private final MenuItemService menuItemService;

    public RestaurantController(RestaurantService restaurantService, MenuItemService menuItemService){
        this.restaurantService = restaurantService;
        this.menuItemService = menuItemService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RestaurantResponse createRestaurant(
            @Valid @RequestBody CreateRestaurantRequest request,
            Authentication authentication
    ){
        User user = (User) authentication.getPrincipal();
        return restaurantService.createRestaurant(request, user);
    }

    @GetMapping("/{restaurantId}/menu")
    public List<MenuItemResponse> getMenusByRestaurantId(@PathVariable Long restaurantId){
        return menuItemService.getRestaurantMenu(restaurantId);
    }
}
