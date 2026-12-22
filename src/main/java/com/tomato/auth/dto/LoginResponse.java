package com.tomato.auth.dto;

public class LoginResponse {
    private String token;
    private long expiresAt;
    private UserResponse userResponse;

    public LoginResponse(String token, long expiresAt, UserResponse userResponse) {
        this.token = token;
        this.expiresAt = expiresAt;
        this.userResponse = userResponse;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public long getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(long expiresAt) {
        this.expiresAt = expiresAt;
    }

    public UserResponse getUserResponse() {
        return userResponse;
    }

    public void setUserResponse(UserResponse userResponse) {
        this.userResponse = userResponse;
    }
}
