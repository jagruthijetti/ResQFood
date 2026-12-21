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

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aoop.project.model.FoodDonation;
import com.aoop.project.service.FoodDonationService;

@RestController
@RequestMapping("/api/donations")
public class FoodDonationController {

    private final FoodDonationService donationService;

    public FoodDonationController(FoodDonationService donationService) {
        this.donationService = donationService;
    }

    // Add donation
    @PostMapping
    public ResponseEntity<FoodDonation> addDonation(
            @RequestBody FoodDonation donation) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(donationService.addDonation(donation));
    }

    // Get all donations
    @GetMapping
    public ResponseEntity<List<FoodDonation>> getAllDonations() {

        return ResponseEntity.ok(donationService.getAllDonations());
    }

    // Get available donations
    @GetMapping("/available")
    public ResponseEntity<List<FoodDonation>> getAvailableDonations() {

        return ResponseEntity.ok(donationService.getAvailableDonations());
    }

    // Get donations by donor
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

        return ResponseEntity.ok(donationService.getDonationById(id));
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
    public ResponseEntity<String> deleteDonation(
            @PathVariable String id) {

        donationService.deleteDonation(id);

        return ResponseEntity.ok("Donation deleted successfully");
    }
}
