/* manage NGO registration and information.

It will allow us to:
- Register an NGO.
- Find an NGO by its ID.
- Find an NGO using its user ID.
- Find an NGO using its email.
- Find NGOs by city.
- View all registered NGOs.
*/


package com.aoop.project.service;

import com.aoop.project.model.NGO;
import com.aoop.project.model.User;
import com.aoop.project.repository.NGORepository;
import com.aoop.project.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class NGOService {

    private final NGORepository ngoRepository;
    private final UserRepository userRepository;

    public NGOService(NGORepository ngoRepository,
                      UserRepository userRepository) {
        this.ngoRepository = ngoRepository;
        this.userRepository = userRepository;
    }

    // Register a new NGO profile
    public NGO registerNGO(NGO ngo) {

        if (ngo.getUserId() == null || ngo.getUserId().isBlank()) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (ngo.getOrganizationName() == null ||
                ngo.getOrganizationName().isBlank()) {
            throw new IllegalArgumentException(
                    "Organization name is required"
            );
        }

        // Check whether the linked user exists
        User user = userRepository.findById(ngo.getUserId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Registered user not found"
                        )
                );

        // Only users with NGO role can create NGO profiles
        if (!User.ROLE_NGO.equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "Only users registered with the NGO role can create NGO profiles"
            );
        }

        // Prevent duplicate NGO profiles for the same user
        if (ngoRepository.findByUserId(ngo.getUserId()).isPresent()) {
            throw new IllegalStateException(
                    "NGO profile already registered for this user"
            );
        }

        // Normalize email
        if (ngo.getEmail() != null) {
            ngo.setEmail(
                    ngo.getEmail().trim().toLowerCase(Locale.ROOT)
            );
        }

        // Prevent duplicate NGO email
        if (ngo.getEmail() != null &&
                ngoRepository.findByEmail(ngo.getEmail()).isPresent()) {
            throw new IllegalStateException(
                    "NGO email already registered"
            );
        }

        // New NGO profiles always require admin verification
        ngo.setId(null);
        ngo.setVerificationStatus(NGO.VERIFICATION_PENDING);

        return ngoRepository.save(ngo);
    }

    // Get NGO by ID
    public Optional<NGO> getNGOById(String id) {
        return ngoRepository.findById(id);
    }

    // Get NGO by user ID
    public Optional<NGO> getNGOByUserId(String userId) {
        return ngoRepository.findByUserId(userId);
    }

    // Get NGO by email
    public Optional<NGO> getNGOByEmail(String email) {
        return ngoRepository.findByEmail(
                email.trim().toLowerCase(Locale.ROOT)
        );
    }

    // Get NGOs by city
    public List<NGO> getNGOsByCity(String city) {
        return ngoRepository.findByCity(city);
    }

    // Get all NGOs
    public List<NGO> getAllNGOs() {
        return ngoRepository.findAll();
    }
}
