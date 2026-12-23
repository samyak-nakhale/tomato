package com.tomato.auth;

import com.tomato.auth.dto.LoginRequest;
import com.tomato.auth.dto.LoginResponse;
import com.tomato.auth.dto.RegisterRequest;
import com.tomato.auth.dto.UserResponse;
import com.tomato.auth.entity.Role;
import com.tomato.auth.entity.User;
import com.tomato.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerUser(@Valid @RequestBody RegisterRequest request){
        return authService.registerUser(request, Role.CUSTOMER);
    }

    @PostMapping("/register/restaurant")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerRestaurantUser(@Valid @RequestBody RegisterRequest request){
        return authService.registerUser(request, Role.RESTAURANT);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest loginRequest){
        return authService.login(loginRequest);
    }

    @GetMapping("/test")
    public String test(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return "Authenticated as: " + user.getEmail();
    }
}
