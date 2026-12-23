package com.tomato.restaurant.service;

import com.tomato.auth.entity.Role;
import com.tomato.auth.entity.User;
import com.tomato.exceptions.AccessDeniedException;
import com.tomato.restaurant.dto.CreateRestaurantRequest;
import com.tomato.restaurant.dto.MenuItemResponse;
import com.tomato.restaurant.dto.RestaurantResponse;
import com.tomato.restaurant.entity.Restaurant;
import com.tomato.restaurant.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RestaurantService {
    private final RestaurantRepository repository;

    public RestaurantService(RestaurantRepository repository){
        this.repository = repository;
    }

    public RestaurantResponse createRestaurant(CreateRestaurantRequest request, User user){
        if(user.getRole() != Role.RESTAURANT){
            throw new AccessDeniedException("Only restaurant users can create a restaurant");
        }

        Restaurant restaurant = new Restaurant();
        restaurant.setUser(user);
        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setLatitude(request.getLatitude());
        restaurant.setLongitude(request.getLongitude());

        restaurant = repository.save(restaurant);

        return new RestaurantResponse(restaurant.getName(), restaurant.getDescription(), restaurant.getLatitude(), restaurant.getLongitude());
    }


}
