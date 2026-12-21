
package com.aoop.project.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.aoop.project.model.DonationRequest;
import com.aoop.project.model.FoodDonation;
import com.aoop.project.model.NGO;
import com.aoop.project.repository.DonationRequestRepository;
import com.aoop.project.repository.FoodDonationRepository;
import com.aoop.project.repository.NGORepository;

@Service
public class DonationRequestService {

    private final DonationRequestRepository requestRepository;
    private final FoodDonationRepository donationRepository;
    private final NGORepository ngoRepository;
    private final DeliveryService deliveryService;

    public DonationRequestService(
            DonationRequestRepository requestRepository,
            FoodDonationRepository donationRepository,
            NGORepository ngoRepository,
            DeliveryService deliveryService) {

        this.requestRepository = requestRepository;
        this.donationRepository = donationRepository;
        this.ngoRepository = ngoRepository;
        this.deliveryService = deliveryService;
    }

    // Submit a donation request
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

        NGO ngo = ngoRepository.findById(request.getNgoId())
                .orElseThrow(() ->
                        new IllegalArgumentException("NGO not found"));

        if (!NGO.STATUS_APPROVED.equals(ngo.getVerificationStatus())) {
            throw new IllegalStateException(
                    "Only approved NGOs can request donations");
        }

        FoodDonation donation = donationRepository.findById(request.getDonationId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Donation not found"));

        if (!FoodDonation.STATUS_AVAILABLE.equals(donation.getStatus())) {
            throw new IllegalStateException(
                    "This donation is not available");
        }

        if (donation.getExpiryDate() == null ||
                !donation.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "This donation has expired");
        }

        request.setId(null);
        request.setDonorId(donation.getDonorId());
        request.setRequestDate(LocalDateTime.now());
        request.setStatus(DonationRequest.STATUS_PENDING);

        return requestRepository.save(request);
    }

    // Get all donation requests
    public List<DonationRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    // Get requests submitted by an NGO
    public List<DonationRequest> getRequestsByNGO(String ngoId) {
        return requestRepository.findByNgoId(ngoId);
    }

    // Get requests related to a donor
    public List<DonationRequest> getRequestsByDonor(String donorId) {
        return requestRepository.findByDonorId(donorId);
    }

    // Get requests for a particular donation
    public List<DonationRequest> getRequestsByDonation(String donationId) {
        return requestRepository.findByDonationId(donationId);
    }

    // Approve a donation request and automatically create a delivery
    public DonationRequest approveRequest(String requestId) {

        DonationRequest request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Request not found"));

        if (!DonationRequest.STATUS_PENDING.equals(request.getStatus())) {
            throw new IllegalStateException(
                    "Only pending requests can be approved");
        }

        FoodDonation donation = donationRepository.findById(request.getDonationId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Donation not found"));

        if (!FoodDonation.STATUS_AVAILABLE.equals(donation.getStatus())) {
            throw new IllegalStateException(
                    "This donation is no longer available");
        }

        if (donation.getExpiryDate() == null ||
                !donation.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "This donation has expired");
        }

        // Approve the request
        request.setStatus(DonationRequest.STATUS_APPROVED);

        // Mark the donation as claimed
        donation.setStatus(FoodDonation.STATUS_CLAIMED);

        requestRepository.save(request);
        donationRepository.save(donation);

        // Automatically create a delivery task for volunteers
        deliveryService.createDelivery(request.getId());

        return request;
    }

    // Reject a donation request
    public DonationRequest rejectRequest(String requestId) {

        DonationRequest request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Request not found"));

        if (!DonationRequest.STATUS_PENDING.equals(request.getStatus())) {
            throw new IllegalStateException(
                    "Only pending requests can be rejected");
        }

        request.setStatus(DonationRequest.STATUS_REJECTED);

        return requestRepository.save(request);
    }
}
