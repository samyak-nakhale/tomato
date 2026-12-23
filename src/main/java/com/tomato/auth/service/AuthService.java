package com.tomato.auth.service;

import com.tomato.auth.dto.LoginRequest;
import com.tomato.auth.dto.LoginResponse;
import com.tomato.auth.dto.RegisterRequest;
import com.tomato.auth.dto.UserResponse;
import com.tomato.auth.entity.Role;
import com.tomato.auth.entity.User;
import com.tomato.auth.repository.UserRepository;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public UserResponse registerUser(RegisterRequest request, Role role){
        if(userRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("Email already registered");
        }
        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);

        user = userRepository.save(user);

        return new UserResponse(request.getUsername(), request.getEmail(), user.getRole());
    }

    public LoginResponse login(LoginRequest loginRequest){
        User user = userRepository.findsByEmail(loginRequest.getEmail());
        if(user == null) throw new RuntimeException("Invalid email or password");

        if(!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())){
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtService.generateToken(user);

        UserResponse userResponse = new UserResponse(user.getUsername(), user.getEmail(), user.getRole());
        return new LoginResponse(token, 900L, userResponse);
    }


}
