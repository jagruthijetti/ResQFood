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

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.aoop.project.model.FoodDonation;
import com.aoop.project.repository.FoodDonationRepository;

@Service
public class FoodDonationService {

    private final FoodDonationRepository donationRepository;

    public FoodDonationService(FoodDonationRepository donationRepository) {
        this.donationRepository = donationRepository;
    }

    // Validate donation details
    private void validateDonation(FoodDonation donation) {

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
            throw new IllegalArgumentException("Quantity is required");
        }

        try {
            double quantity = Double.parseDouble(donation.getQuantity());

            if (!Double.isFinite(quantity) || quantity <= 0) {
                throw new IllegalArgumentException(
                        "Quantity must be a positive number");
            }
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Quantity must be a valid number");
        }

        if (donation.getFoodType() == null ||
                donation.getFoodType().isBlank()) {
            throw new IllegalArgumentException("Food type is required");
        }

        if (donation.getPickupAddress() == null ||
                donation.getPickupAddress().isBlank()) {
            throw new IllegalArgumentException("Pickup address is required");
        }

        if (donation.getExpiryDate() == null ||
                !donation.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Expiry date must be in the future");
        }
    }

    // Add a new food donation
    public FoodDonation addDonation(FoodDonation donation) {

        validateDonation(donation);

        donation.setId(null);
        donation.setFoodName(donation.getFoodName().trim());
        donation.setQuantity(donation.getQuantity().trim());
        donation.setFoodType(donation.getFoodType().trim());
        donation.setPickupAddress(donation.getPickupAddress().trim());
        donation.setStatus(FoodDonation.STATUS_AVAILABLE);

        return donationRepository.save(donation);
    }

    // Get all donations
    public List<FoodDonation> getAllDonations() {
        return donationRepository.findAll();
    }

    // Get available donations
    public List<FoodDonation> getAvailableDonations() {

        List<FoodDonation> donations =
                donationRepository.findByStatus(FoodDonation.STATUS_AVAILABLE);

        LocalDateTime now = LocalDateTime.now();

        return donations.stream()
                .filter(donation -> donation.getExpiryDate() != null)
                .filter(donation -> donation.getExpiryDate().isAfter(now))
                .toList();
    }

    // Get donations by donor
    public List<FoodDonation> getDonationsByDonor(String donorId) {
        return donationRepository.findByDonorId(donorId);
    }

    // Get donation by ID
    public FoodDonation getDonationById(String id) {

        return donationRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Donation not found"));
    }

    // Update an existing donation
    public FoodDonation updateDonation(String id, FoodDonation updatedDonation) {

        FoodDonation existingDonation = getDonationById(id);

        if (!FoodDonation.STATUS_AVAILABLE.equals(existingDonation.getStatus())) {
            throw new IllegalStateException(
                    "Only available donations can be updated");
        }

        validateDonation(updatedDonation);

        existingDonation.setFoodName(updatedDonation.getFoodName().trim());
        existingDonation.setDescription(updatedDonation.getDescription());
        existingDonation.setQuantity(updatedDonation.getQuantity().trim());
        existingDonation.setFoodType(updatedDonation.getFoodType().trim());
        existingDonation.setPickupAddress(
                updatedDonation.getPickupAddress().trim());
        existingDonation.setExpiryDate(updatedDonation.getExpiryDate());

        return donationRepository.save(existingDonation);
    }

    // Delete a donation
    public void deleteDonation(String id) {

        FoodDonation donation = getDonationById(id);

        if (!FoodDonation.STATUS_AVAILABLE.equals(donation.getStatus())) {
            throw new IllegalStateException(
                    "Only available donations can be deleted");
        }

        donationRepository.delete(donation);
    }
}
