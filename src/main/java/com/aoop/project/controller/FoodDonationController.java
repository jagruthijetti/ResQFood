/*
handles food donation operations between donors and NGOs.

It will provide APIs to:
- Add a food donation.
- View all donations.
- View available donations.
- View donations posted by a particular donor.
- View a donation by ID.
- Update a donation.
- Delete a donation 
 */


package com.aoop.project.controller;

import com.aoop.project.model.FoodDonation;
import com.aoop.project.service.FoodDonationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/donations")
@CrossOrigin(origins = "*")
public class FoodDonationController {

    private final FoodDonationService donationService;

    public FoodDonationController(FoodDonationService donationService) {
        this.donationService = donationService;
    }

    // Add a new food donation
    @PostMapping
    public ResponseEntity<FoodDonation> addDonation(
            @RequestBody FoodDonation donation) {

        FoodDonation savedDonation =
                donationService.addDonation(donation);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedDonation);
    }

    // Get all donations
    @GetMapping
    public ResponseEntity<List<FoodDonation>> getAllDonations() {
        return ResponseEntity.ok(
                donationService.getAllDonations());
    }

    // Get available donations
    @GetMapping("/available")
    public ResponseEntity<List<FoodDonation>> getAvailableDonations() {
        return ResponseEntity.ok(
                donationService.getAvailableDonations());
    }

    // Get donations by donor ID
    @GetMapping("/donor/{donorId}")
    public ResponseEntity<List<FoodDonation>> getDonationsByDonor(
            @PathVariable String donorId) {

        return ResponseEntity.ok(
                donationService.getDonationsByDonor(donorId));
    }

    // Get donation by ID
    @GetMapping("/{id}")
    public ResponseEntity<FoodDonation> getDonationById(
            @PathVariable String id) {

        Optional<FoodDonation> donation =
                donationService.getDonationById(id);

        return donation.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Update donation
    @PutMapping("/{id}")
    public ResponseEntity<FoodDonation> updateDonation(
            @PathVariable String id,
            @RequestBody FoodDonation donation) {

        return ResponseEntity.ok(
                donationService.updateDonation(id, donation));
    }

    // Delete donation
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDonation(
            @PathVariable String id) {

        donationService.deleteDonation(id);
        return ResponseEntity.noContent().build();
    }
}
