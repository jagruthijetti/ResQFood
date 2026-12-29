package com.aoop.project.dto;

import com.aoop.project.model.User;

public record UserResponse(String id, String name, String email, String phone, String role) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone(), user.getRole());
    }
}
