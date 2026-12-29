package com.aoop.project.controller;

import com.aoop.project.dto.LoginRequest;
import com.aoop.project.model.User;
import com.aoop.project.service.JwtService;
import com.aoop.project.service.UserService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService users;
    private final JwtService jwt;

    public AuthController(UserService users, JwtService jwt) {
        this.users = users;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequest request) {
        return response(users.login(request, false));
    }

    @PostMapping("/admin/login")
    public Map<String, String> adminLogin(@Valid @RequestBody LoginRequest request) {
        return response(users.login(request, true));
    }

    private Map<String, String> response(User user) {
        return Map.of("message", "Login successful", "token", jwt.generateToken(user),
                "id", user.getId(), "name", user.getName(), "email", user.getEmail(), "role", user.getRole());
    }
}
