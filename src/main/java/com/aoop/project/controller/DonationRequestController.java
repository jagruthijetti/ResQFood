
package com.aoop.project.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.aoop.project.model.DonationRequest;
import com.aoop.project.service.DonationRequestService;

@RestController
@RequestMapping("/api/requests")
public class DonationRequestController {

    private final DonationRequestService requestService;

    public DonationRequestController(
            DonationRequestService requestService) {
        this.requestService = requestService;
    }

    // Submit a donation request
    @PostMapping
    public ResponseEntity<DonationRequest> submitRequest(
            @RequestBody DonationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requestService.submitRequest(request));
    }

    // Get all requests
    @GetMapping
    public ResponseEntity<List<DonationRequest>> getAllRequests() {
        return ResponseEntity.ok(
                requestService.getAllRequests());
    }

    // Get requests by NGO
    @GetMapping("/ngo/{ngoId}")
    public ResponseEntity<List<DonationRequest>> getRequestsByNGO(
            @PathVariable String ngoId) {

        return ResponseEntity.ok(
                requestService.getRequestsByNGO(ngoId));
    }

    // Get requests by donor
    @GetMapping("/donor/{donorId}")
    public ResponseEntity<List<DonationRequest>> getRequestsByDonor(
            @PathVariable String donorId) {

        return ResponseEntity.ok(
                requestService.getRequestsByDonor(donorId));
    }

    // Get requests by donation
    @GetMapping("/donation/{donationId}")
    public ResponseEntity<List<DonationRequest>> getRequestsByDonation(
            @PathVariable String donationId) {

        return ResponseEntity.ok(
                requestService.getRequestsByDonation(donationId));
    }

    // Approve a request
    @PutMapping("/{requestId}/approve")
    public ResponseEntity<DonationRequest> approveRequest(
            @PathVariable String requestId) {

        return ResponseEntity.ok(
                requestService.approveRequest(requestId));
    }

    // Reject a request
    @PutMapping("/{requestId}/reject")
    public ResponseEntity<DonationRequest> rejectRequest(
            @PathVariable String requestId) {

        return ResponseEntity.ok(
                requestService.rejectRequest(requestId));
    }
}
