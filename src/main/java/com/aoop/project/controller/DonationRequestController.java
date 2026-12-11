/*manages food requests made by NGOs.

It will allow us to:
- Submit a food request.
- View all requests.
- View requests made by a particular NGO.
- View requests received by a donor.
- View requests for a particular donation.
- Approve or reject requests 
*/

package com.aoop.project.controller;

import com.aoop.project.model.DonationRequest;
import com.aoop.project.service.DonationRequestService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/requests")
@CrossOrigin(origins = "*")
public class DonationRequestController {

    private final DonationRequestService requestService;

    public DonationRequestController(
            DonationRequestService requestService) {
        this.requestService = requestService;
    }

    // Submit a food request
    @PostMapping
    public ResponseEntity<?> submitRequest(
            @RequestBody DonationRequest request) {

        try {
            DonationRequest savedRequest =
                    requestService.submitRequest(request);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedRequest);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Get all requests
    @GetMapping
    public ResponseEntity<?> getAllRequests() {
        return ResponseEntity.ok(requestService.getAllRequests());
    }

    // Get requests by NGO
    @GetMapping("/ngo/{ngoId}")
    public ResponseEntity<?> getRequestsByNGO(
            @PathVariable String ngoId) {

        return ResponseEntity.ok(
                requestService.getRequestsByNGO(ngoId));
    }

    // Get requests by donor
    @GetMapping("/donor/{donorId}")
    public ResponseEntity<?> getRequestsByDonor(
            @PathVariable String donorId) {

        return ResponseEntity.ok(
                requestService.getRequestsByDonor(donorId));
    }

    // Get requests for a donation
    @GetMapping("/donation/{donationId}")
    public ResponseEntity<?> getRequestsByDonation(
            @PathVariable String donationId) {

        return ResponseEntity.ok(
                requestService.getRequestsByDonation(donationId));
    }

    // Approve a request
    @PutMapping("/{requestId}/approve")
    public ResponseEntity<?> approveRequest(
            @PathVariable String requestId) {

        try {
            return ResponseEntity.ok(
                    requestService.approveRequest(requestId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Reject a request
    @PutMapping("/{requestId}/reject")
    public ResponseEntity<?> rejectRequest(
            @PathVariable String requestId) {

        try {
            return ResponseEntity.ok(
                    requestService.rejectRequest(requestId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }
}
