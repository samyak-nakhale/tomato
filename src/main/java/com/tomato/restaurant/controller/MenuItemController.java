package com.tomato.restaurant.controller;

import com.tomato.auth.entity.User;
import com.tomato.restaurant.dto.CreateMenuItemRequest;
import com.tomato.restaurant.dto.MenuItemResponse;
import com.tomato.restaurant.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/menu-items")
public class MenuItemController {
    private final MenuItemService service;

    public MenuItemController(MenuItemService service){
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItemResponse createMenuItem(
            @Valid @RequestBody CreateMenuItemRequest request,
            Authentication authentication){
        User user = (User) authentication.getPrincipal();
        return service.createMenuItem(request, user);
    }
}
