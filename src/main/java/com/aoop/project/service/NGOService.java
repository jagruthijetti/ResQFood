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

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.aoop.project.model.NGO;
import com.aoop.project.model.User;
import com.aoop.project.repository.NGORepository;
import com.aoop.project.repository.UserRepository;

@Service
public class NGOService {

    private final NGORepository ngoRepository;
    private final UserRepository userRepository;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9]{10}$");

    public NGOService(NGORepository ngoRepository,
            UserRepository userRepository) {
        this.ngoRepository = ngoRepository;
        this.userRepository = userRepository;
    }

    private void validateNGO(NGO ngo) {

        if (ngo.getUserId() == null || ngo.getUserId().isBlank()) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (ngo.getOrganizationName() == null ||
                ngo.getOrganizationName().isBlank()) {
            throw new IllegalArgumentException(
                    "Organization name is required");
        }

        if (ngo.getRegistrationNumber() == null ||
                ngo.getRegistrationNumber().isBlank()) {
            throw new IllegalArgumentException(
                    "Registration number is required");
        }

        if (ngo.getContactPerson() == null ||
                ngo.getContactPerson().isBlank()) {
            throw new IllegalArgumentException(
                    "Contact person is required");
        }

        if (ngo.getAddress() == null || ngo.getAddress().isBlank()) {
            throw new IllegalArgumentException("Address is required");
        }

        if (ngo.getCity() == null || ngo.getCity().isBlank()) {
            throw new IllegalArgumentException("City is required");
        }

        if (ngo.getPhone() == null ||
                !PHONE_PATTERN.matcher(ngo.getPhone().trim()).matches()) {
            throw new IllegalArgumentException(
                    "Phone number must contain exactly 10 digits");
        }

        if (ngo.getEmail() == null ||
                !EMAIL_PATTERN.matcher(ngo.getEmail().trim()).matches()) {
            throw new IllegalArgumentException(
                    "Please provide a valid email address");
        }
    }

    // Register NGO profile
    public NGO createNGO(NGO ngo) {

        validateNGO(ngo);

        User user = userRepository.findById(ngo.getUserId())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!User.ROLE_NGO.equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "The selected user is not registered as an NGO");
        }

        if (ngoRepository.findByUserId(ngo.getUserId()).isPresent()) {
            throw new IllegalArgumentException(
                    "An NGO profile already exists for this user");
        }

        String email = ngo.getEmail().trim().toLowerCase();
        String registrationNumber =
                ngo.getRegistrationNumber().trim().toUpperCase();

        if (ngoRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "An NGO with this email already exists");
        }

        if (ngoRepository.findByRegistrationNumber(registrationNumber)
                .isPresent()) {
            throw new IllegalArgumentException(
                    "This registration number is already registered");
        }

        ngo.setId(null);
        ngo.setOrganizationName(ngo.getOrganizationName().trim());
        ngo.setRegistrationNumber(registrationNumber);
        ngo.setContactPerson(ngo.getContactPerson().trim());
        ngo.setAddress(ngo.getAddress().trim());
        ngo.setCity(ngo.getCity().trim());
        ngo.setPhone(ngo.getPhone().trim());
        ngo.setEmail(email);

        // NGO verification must be performed by an admin
        ngo.setVerificationStatus(NGO.STATUS_PENDING);

        return ngoRepository.save(ngo);
    }

    // Get all NGOs
    public List<NGO> getAllNGOs() {
        return ngoRepository.findAll();
    }

    // Get NGO by ID
    public NGO getNGOById(String id) {
        return ngoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("NGO not found"));
    }

    // Get NGO by user ID
    public NGO getNGOByUserId(String userId) {
        return ngoRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "NGO profile not found for this user"));
    }

    // Get NGOs by city
    public List<NGO> getNGOsByCity(String city) {
        return ngoRepository.findByCity(city);
    }

    // Get NGOs by verification status
    public List<NGO> getNGOsByVerificationStatus(String status) {

        if (!List.of(
                NGO.STATUS_PENDING,
                NGO.STATUS_APPROVED,
                NGO.STATUS_REJECTED).contains(status)) {
            throw new IllegalArgumentException(
                    "Invalid NGO verification status");
        }

        return ngoRepository.findByVerificationStatus(status);
    }
}
