package com.aoop.project.controller;

import com.aoop.project.dto.RegisterRequest;
import com.aoop.project.dto.UserResponse;
import com.aoop.project.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return users.registerUser(request);
    }

    @GetMapping("/me")
    public UserResponse me() {
        return users.me();
    }
}
