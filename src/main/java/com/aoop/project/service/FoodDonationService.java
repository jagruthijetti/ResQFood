// handles all the food donation operations in ResQFood
/* allow donors to:
- Add food donations.
- View all donations.
- View available donations.
- View donations posted by a particular donor.
- Update donation details.
- Delete donations
*/


package com.aoop.project.service;

import com.aoop.project.model.FoodDonation;
import com.aoop.project.repository.FoodDonationRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FoodDonationService {

    private final FoodDonationRepository donationRepository;

    public FoodDonationService(FoodDonationRepository donationRepository) {
        this.donationRepository = donationRepository;
    }

    // Add a new food donation
    public FoodDonation addDonation(FoodDonation donation) {

        if (donation.getDonorId() == null ||
                donation.getDonorId().isBlank()) {
            throw new IllegalArgumentException("Donor ID is required");
        }

        if (donation.getFoodName() == null ||
                donation.getFoodName().isBlank()) {
            throw new IllegalArgumentException("Food name is required");
        }

        if (donation.getQuantity() == null ||
                donation.getQuantity().isBlank()) {
            throw new IllegalArgumentException("Food quantity is required");
        }

        if (donation.getExpiryDate() == null ||
                !donation.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Expiry date must be in the future"
            );
        }

        // New donations always start as AVAILABLE
        donation.setId(null);
        donation.setStatus(FoodDonation.STATUS_AVAILABLE);

        return donationRepository.save(donation);
    }

    // Get all donations
    public List<FoodDonation> getAllDonations() {
        return donationRepository.findAll();
    }

    // Get available donations
    public List<FoodDonation> getAvailableDonations() {
        return donationRepository.findByStatus(
                FoodDonation.STATUS_AVAILABLE
        );
    }

    // Get donations by donor ID
    public List<FoodDonation> getDonationsByDonor(String donorId) {
        return donationRepository.findByDonorId(donorId);
    }

    // Get donation by ID
    public Optional<FoodDonation> getDonationById(String id) {
        return donationRepository.findById(id);
    }

    // Update donation details
    public FoodDonation updateDonation(
            String id, FoodDonation updatedDonation) {

        FoodDonation donation = donationRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Donation not found")
                );

        // Only AVAILABLE donations can be edited
        if (!FoodDonation.STATUS_AVAILABLE.equals(donation.getStatus())) {
            throw new IllegalStateException(
                    "Only available donations can be updated"
            );
        }

        if (updatedDonation.getFoodName() == null ||
                updatedDonation.getFoodName().isBlank()) {
            throw new IllegalArgumentException("Food name is required");
        }

        if (updatedDonation.getQuantity() == null ||
                updatedDonation.getQuantity().isBlank()) {
            throw new IllegalArgumentException("Food quantity is required");
        }

        if (updatedDonation.getExpiryDate() == null ||
                !updatedDonation.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Expiry date must be in the future"
            );
        }

        // Update only editable fields.
        // Donor ID and status cannot be changed here.
        donation.setFoodName(updatedDonation.getFoodName());
        donation.setDescription(updatedDonation.getDescription());
        donation.setQuantity(updatedDonation.getQuantity());
        donation.setFoodType(updatedDonation.getFoodType());
        donation.setPickupAddress(updatedDonation.getPickupAddress());
        donation.setExpiryDate(updatedDonation.getExpiryDate());

        return donationRepository.save(donation);
    }

    // Delete donation
    public void deleteDonation(String id) {

        FoodDonation donation = donationRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Donation not found")
                );

        if (!FoodDonation.STATUS_AVAILABLE.equals(donation.getStatus())) {
            throw new IllegalStateException(
                    "Only available donations can be deleted"
            );
        }

        donationRepository.deleteById(id);
    }
}
