package com.bookhive.authservice.dto;

import com.bookhive.authservice.model.User;

public record UserResponse(Long id, String username, String email, String phone, String role) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().name());
    }
}
