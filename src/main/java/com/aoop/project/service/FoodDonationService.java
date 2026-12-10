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
        donation.setStatus("AVAILABLE");
        return donationRepository.save(donation);
    }

    // Get all donations
    public List<FoodDonation> getAllDonations() {
        return donationRepository.findAll();
    }

    // Get available donations
    public List<FoodDonation> getAvailableDonations() {
        return donationRepository.findByStatus("AVAILABLE");
    }

    // Get donations by donor ID
    public List<FoodDonation> getDonationsByDonor(String donorId) {
        return donationRepository.findByDonorId(donorId);
    }

    // Get donation by ID
    public Optional<FoodDonation> getDonationById(String id) {
        return donationRepository.findById(id);
    }

    // Update a donation
    public FoodDonation updateDonation(String id, FoodDonation updatedDonation) {

        Optional<FoodDonation> existingDonation =
                donationRepository.findById(id);

        if (existingDonation.isEmpty()) {
            throw new RuntimeException("Donation not found");
        }

        FoodDonation donation = existingDonation.get();

        donation.setFoodName(updatedDonation.getFoodName());
        donation.setDescription(updatedDonation.getDescription());
        donation.setQuantity(updatedDonation.getQuantity());
        donation.setFoodType(updatedDonation.getFoodType());
        donation.setPickupAddress(updatedDonation.getPickupAddress());
        donation.setExpiryDate(updatedDonation.getExpiryDate());

        return donationRepository.save(donation);
    }

    // Delete a donation
    public void deleteDonation(String id) {
        if (!donationRepository.existsById(id)) {
            throw new RuntimeException("Donation not found");
        }

        donationRepository.deleteById(id);
    }
}
