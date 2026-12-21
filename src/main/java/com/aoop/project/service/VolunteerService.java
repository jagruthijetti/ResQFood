
package com.aoop.project.service;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.aoop.project.model.User;
import com.aoop.project.model.Volunteer;
import com.aoop.project.repository.UserRepository;
import com.aoop.project.repository.VolunteerRepository;

@Service
public class VolunteerService {

    private final VolunteerRepository volunteerRepository;
    private final UserRepository userRepository;

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9]{10}$");

    private static final List<String> ALLOWED_VEHICLES =
            List.of("BICYCLE", "MOTORCYCLE", "CAR", "VAN", "NONE");

    public VolunteerService(
            VolunteerRepository volunteerRepository,
            UserRepository userRepository) {

        this.volunteerRepository = volunteerRepository;
        this.userRepository = userRepository;
    }

    // Validate volunteer details
    private void validateVolunteer(Volunteer volunteer) {

        if (volunteer.getUserId() == null ||
                volunteer.getUserId().isBlank()) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (volunteer.getFullName() == null ||
                volunteer.getFullName().isBlank()) {
            throw new IllegalArgumentException("Full name is required");
        }

        if (volunteer.getPhone() == null ||
                !PHONE_PATTERN.matcher(volunteer.getPhone().trim()).matches()) {
            throw new IllegalArgumentException(
                    "Phone number must contain exactly 10 digits");
        }

        if (volunteer.getCity() == null ||
                volunteer.getCity().isBlank()) {
            throw new IllegalArgumentException("City is required");
        }

        if (volunteer.getAddress() == null ||
                volunteer.getAddress().isBlank()) {
            throw new IllegalArgumentException("Address is required");
        }

        if (volunteer.getAvailability() == null ||
                volunteer.getAvailability().isBlank()) {
            throw new IllegalArgumentException("Availability is required");
        }

        if (volunteer.getVehicleType() == null ||
                volunteer.getVehicleType().isBlank()) {
            throw new IllegalArgumentException("Vehicle type is required");
        }

        String vehicleType =
                volunteer.getVehicleType().trim().toUpperCase();

        if (!ALLOWED_VEHICLES.contains(vehicleType)) {
            throw new IllegalArgumentException(
                    "Vehicle type must be BICYCLE, MOTORCYCLE, CAR, VAN or NONE");
        }
    }

    // Register volunteer profile
    public Volunteer createVolunteer(Volunteer volunteer) {

        validateVolunteer(volunteer);

        User user = userRepository.findById(volunteer.getUserId())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!User.ROLE_VOLUNTEER.equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "The selected user is not registered as a volunteer");
        }

        if (volunteerRepository.existsByUserId(volunteer.getUserId())) {
            throw new IllegalArgumentException(
                    "A volunteer profile already exists for this user");
        }

        volunteer.setId(null);
        volunteer.setFullName(volunteer.getFullName().trim());
        volunteer.setPhone(volunteer.getPhone().trim());
        volunteer.setCity(volunteer.getCity().trim());
        volunteer.setAddress(volunteer.getAddress().trim());
        volunteer.setAvailability(
                volunteer.getAvailability().trim().toUpperCase());
        volunteer.setVehicleType(
                volunteer.getVehicleType().trim().toUpperCase());

        // Only admin can approve volunteers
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
                        new IllegalArgumentException(
                                "Volunteer profile not found"));
    }

    // Get volunteers by city
    public List<Volunteer> getVolunteersByCity(String city) {
        return volunteerRepository.findByCity(city);
    }

    // Get volunteers by verification status
    public List<Volunteer> getVolunteersByVerificationStatus(String status) {

        if (!List.of(
                Volunteer.STATUS_PENDING,
                Volunteer.STATUS_APPROVED,
                Volunteer.STATUS_REJECTED).contains(status)) {
            throw new IllegalArgumentException(
                    "Invalid volunteer verification status");
        }

        return volunteerRepository.findByVerificationStatus(status);
    }
}
