/* handles the process of NGOs requesting food donations.

It will allow us to:
- Submit a food request.
- View all requests.
- View requests made by a particular NGO.
- View requests received by a donor.
- Approve or reject requests.
- Track request status. 
*/


package com.aoop.project.service;

import com.aoop.project.model.DonationRequest;
import com.aoop.project.model.FoodDonation;
import com.aoop.project.model.NGO;
import com.aoop.project.repository.DonationRequestRepository;
import com.aoop.project.repository.FoodDonationRepository;
import com.aoop.project.repository.NGORepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DonationRequestService {

    private final DonationRequestRepository requestRepository;
    private final FoodDonationRepository donationRepository;
    private final NGORepository ngoRepository;

    public DonationRequestService(
            DonationRequestRepository requestRepository,
            FoodDonationRepository donationRepository,
            NGORepository ngoRepository) {

        this.requestRepository = requestRepository;
        this.donationRepository = donationRepository;
        this.ngoRepository = ngoRepository;
    }

    // Submit a food request
    public DonationRequest submitRequest(DonationRequest request) {

        if (request.getDonationId() == null ||
                request.getDonationId().isBlank()) {
            throw new IllegalArgumentException("Donation ID is required");
        }

        if (request.getNgoId() == null ||
                request.getNgoId().isBlank()) {
            throw new IllegalArgumentException("NGO ID is required");
        }

        if (request.getRequestedQuantity() == null ||
                request.getRequestedQuantity().isBlank()) {
            throw new IllegalArgumentException("Requested quantity is required");
        }

        // Check whether the NGO exists
        NGO ngo = ngoRepository.findById(request.getNgoId())
                .orElseThrow(() ->
                        new IllegalArgumentException("NGO not found"));

        // Only approved NGOs can request donations
        if (!"APPROVED".equals(ngo.getVerificationStatus())) {
            throw new IllegalStateException(
                    "Only approved NGOs can request food donations");
        }

        // Check whether the donation exists
        FoodDonation donation = donationRepository
                .findById(request.getDonationId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Donation not found"));

        // Check donation availability
        if (!FoodDonation.STATUS_AVAILABLE.equals(donation.getStatus())) {
            throw new IllegalStateException(
                    "Food donation is not available");
        }

        if (donation.getExpiryDate() == null ||
                !donation.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "Food donation has expired");
        }

        // Set values from trusted database records
        request.setId(null);
        request.setDonorId(donation.getDonorId());
        request.setRequestDate(LocalDateTime.now());
        request.setStatus(DonationRequest.STATUS_PENDING);

        return requestRepository.save(request);
    }

    // Get all requests
    public List<DonationRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    // Get requests by NGO
    public List<DonationRequest> getRequestsByNGO(String ngoId) {
        return requestRepository.findByNgoId(ngoId);
    }

    // Get requests by donor
    public List<DonationRequest> getRequestsByDonor(String donorId) {
        return requestRepository.findByDonorId(donorId);
    }

    // Get requests for a donation
    public List<DonationRequest> getRequestsByDonation(String donationId) {
        return requestRepository.findByDonationId(donationId);
    }

    // Approve a request
    public DonationRequest approveRequest(String requestId) {

        DonationRequest request = requestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Request not found"));

        if (!DonationRequest.STATUS_PENDING.equals(request.getStatus())) {
            throw new IllegalStateException("Request is not pending");
        }

        FoodDonation donation = donationRepository
                .findById(request.getDonationId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Donation not found"));

        if (!FoodDonation.STATUS_AVAILABLE.equals(donation.getStatus())) {
            throw new IllegalStateException(
                    "Donation is no longer available");
        }

        if (donation.getExpiryDate() == null ||
                !donation.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "Food donation has expired");
        }

        // Approve the selected request
        request.setStatus(DonationRequest.STATUS_APPROVED);

        // Mark the donation as claimed
        donation.setStatus(FoodDonation.STATUS_CLAIMED);

        requestRepository.save(request);
        donationRepository.save(donation);

        // Reject other pending requests for the same donation
        List<DonationRequest> otherRequests =
                requestRepository.findByDonationId(request.getDonationId());

        for (DonationRequest otherRequest : otherRequests) {
            if (!otherRequest.getId().equals(requestId) &&
                    DonationRequest.STATUS_PENDING.equals(otherRequest.getStatus())) {

                otherRequest.setStatus(DonationRequest.STATUS_REJECTED);
                requestRepository.save(otherRequest);
            }
        }

        return request;
    }

    // Reject a request
    public DonationRequest rejectRequest(String requestId) {

        DonationRequest request = requestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Request not found"));

        if (!DonationRequest.STATUS_PENDING.equals(request.getStatus())) {
            throw new IllegalStateException("Request is not pending");
        }

        request.setStatus(DonationRequest.STATUS_REJECTED);

        return requestRepository.save(request);
    }
}
