package com.aoop.project.service;

import com.aoop.project.dto.*;
import com.aoop.project.model.User;
import com.aoop.project.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final CurrentUser current;

    public UserService(UserRepository users, PasswordEncoder encoder, CurrentUser current) {
        this.users = users;
        this.encoder = encoder;
        this.current = current;
    }

    public UserResponse registerUser(RegisterRequest request) {
        String role = request.getRole().trim().toUpperCase(Locale.ROOT);
        if (!User.PUBLIC_ROLES.contains(role)) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid registration role");
        }
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        checkPasswordSize(request.getPassword());
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(CONFLICT, "Email already registered");
        }
        User user = new User(request.getName().trim(), email, encoder.encode(request.getPassword()),
                request.getPhone(), role);
        return UserResponse.from(users.insert(user));
    }

    private void checkPasswordSize(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(BAD_REQUEST, "Password exceeds 72 bytes");
        }
    }

    public User login(LoginRequest request, boolean admin) {
        checkPasswordSize(request.getPassword());
        return users.findByEmail(request.getEmail().trim().toLowerCase(Locale.ROOT))
                .filter(user -> encoder.matches(request.getPassword(), user.getPassword()))
                .filter(user -> admin ? User.ROLE_ADMIN.equals(user.getRole()) : User.PUBLIC_ROLES.contains(user.getRole()))
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Invalid email or password"));
    }

    public UserResponse me() {
        return users.findById(current.id()).map(UserResponse::from)
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED));
    }
}
