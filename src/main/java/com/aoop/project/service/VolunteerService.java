
package com.aoop.project.service;

import com.aoop.project.model.User;
import com.aoop.project.model.Volunteer;
import com.aoop.project.repository.UserRepository;
import com.aoop.project.repository.VolunteerRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VolunteerService {

    private final VolunteerRepository volunteerRepository;
    private final UserRepository userRepository;

    public VolunteerService(
            VolunteerRepository volunteerRepository,
            UserRepository userRepository) {

        this.volunteerRepository = volunteerRepository;
        this.userRepository = userRepository;
    }

    // Register volunteer profile
    public Volunteer registerVolunteer(Volunteer volunteer) {

        if (volunteer.getUserId() == null ||
                volunteer.getUserId().isBlank()) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (volunteer.getFullName() == null ||
                volunteer.getFullName().isBlank()) {
            throw new IllegalArgumentException("Full name is required");
        }

        if (volunteer.getPhone() == null ||
                volunteer.getPhone().isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }

        if (volunteer.getCity() == null ||
                volunteer.getCity().isBlank()) {
            throw new IllegalArgumentException("City is required");
        }

        // Check whether user exists
        User user = userRepository.findById(volunteer.getUserId())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        // Only VOLUNTEER accounts can create volunteer profiles
        if (!User.ROLE_VOLUNTEER.equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "This account is not registered as a volunteer");
        }

        // Prevent duplicate volunteer profiles
        if (volunteerRepository.existsByUserId(volunteer.getUserId())) {
            throw new IllegalStateException(
                    "Volunteer profile already exists");
        }

        volunteer.setId(null);
        volunteer.setVerificationStatus(Volunteer.STATUS_PENDING);

        return volunteerRepository.save(volunteer);
    }

    // Get all volunteers
    public List<Volunteer> getAllVolunteers() {
        return volunteerRepository.findAll();
    }

    // Get volunteer by ID
    public Volunteer getVolunteerById(String id) {
        return volunteerRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Volunteer not found"));
    }

    // Get volunteer by user ID
    public Volunteer getVolunteerByUserId(String userId) {
        return volunteerRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Volunteer not found"));
    }

    // Get volunteers by city
    public List<Volunteer> getVolunteersByCity(String city) {
        return volunteerRepository.findByCity(city);
    }

    // Get volunteers by verification status
    public List<Volunteer> getVolunteersByStatus(String status) {
        return volunteerRepository.findByVerificationStatus(
                status.toUpperCase());
    }
}
