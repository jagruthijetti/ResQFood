
package com.aoop.project.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.aoop.project.model.User;
import com.aoop.project.repository.UserRepository;

@Component
public class AdminSetup implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.name:}")
    private String adminName;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Value("${app.admin.phone:}")
    private String adminPhone;

    public AdminSetup(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {

        // Do not create an admin unless credentials are configured.
        if (adminName.isBlank()
                || adminEmail.isBlank()
                || adminPassword.isBlank()
                || adminPhone.isBlank()) {

            System.out.println(
                    "Admin setup skipped: admin environment variables are not configured.");

            return;
        }

        String email = adminEmail.trim().toLowerCase();

        // Check whether this email already exists.
        var existingUser = userRepository.findByEmail(email);

        if (existingUser.isPresent()) {

            if (!User.ROLE_ADMIN.equals(
                    existingUser.get().getRole())) {

                throw new IllegalStateException(
                        "The configured admin email already belongs to a non-admin account.");
            }

            System.out.println(
                    "Admin account already exists. No new admin created.");

            return;
        }

        if (adminPassword.length() < 12) {
            throw new IllegalArgumentException(
                    "Admin password must contain at least 12 characters.");
        }

        // Create the admin account.
        User admin = new User();

        admin.setName(adminName.trim());
        admin.setEmail(email);
        admin.setPassword(
                passwordEncoder.encode(adminPassword));
        admin.setPhone(adminPhone.trim());
        admin.setRole(User.ROLE_ADMIN);

        userRepository.save(admin);

        System.out.println(
                "Admin account created successfully.");
    }
}
