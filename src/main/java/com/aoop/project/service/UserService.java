
package com.aoop.project.service;

import com.aoop.project.model.User;
import com.aoop.project.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register a new public user
    public User registerUser(User user) {

        // Normalize email and role
        user.setEmail(user.getEmail().trim().toLowerCase(Locale.ROOT));
        user.setRole(user.getRole().trim().toUpperCase(Locale.ROOT));

        // Only DONOR, NGO and VOLUNTEER can register publicly
        if (!user.getRole().equals(User.ROLE_DONOR) &&
            !user.getRole().equals(User.ROLE_NGO) &&
            !user.getRole().equals(User.ROLE_VOLUNTEER)) {

            throw new IllegalArgumentException(
                "Only DONOR, NGO and VOLUNTEER can register publicly"
            );
        }

        // Check whether email is already registered
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalStateException("Email already registered");
        }

        // Hash password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    // Login for public users
    public Optional<User> loginUser(String email, String password) {

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        Optional<User> user = userRepository.findByEmail(normalizedEmail);

        if (user.isPresent()) {

            User existingUser = user.get();

            // Admin must use the separate admin login flow
            if (User.ROLE_ADMIN.equals(existingUser.getRole())) {
                return Optional.empty();
            }

            if (passwordEncoder.matches(password, existingUser.getPassword())) {
                return user;
            }
        }

        return Optional.empty();
    }

    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(
            email.trim().toLowerCase(Locale.ROOT)
        );
    }

    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
