
package com.aoop.project.service;

import java.math.BigDecimal;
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

        if (request.getDonationId() == null
                || request.getDonationId().isBlank()) {
            throw new IllegalArgumentException("Donation ID is required");
        }

        if (request.getNgoId() == null
                || request.getNgoId().isBlank()) {
            throw new IllegalArgumentException("NGO ID is required");
        }

        if (request.getRequestedQuantity() == null
                || request.getRequestedQuantity().isBlank()) {
            throw new IllegalArgumentException("Requested quantity is required");
        }

        BigDecimal requestedQuantity;

        try {
            requestedQuantity = new BigDecimal(
                    request.getRequestedQuantity().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Requested quantity must be a valid number");
        }

        if (requestedQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Requested quantity must be greater than zero");
        }

        // Check NGO
        NGO ngo = ngoRepository.findById(request.getNgoId())
                .orElseThrow(() ->
                        new IllegalArgumentException("NGO not found"));

        if (!NGO.STATUS_APPROVED.equals(ngo.getVerificationStatus())) {
            throw new IllegalStateException(
                    "Only approved NGOs can request donations");
        }

        // Check donation
        FoodDonation donation = donationRepository
                .findById(request.getDonationId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Donation not found"));

        if (!FoodDonation.STATUS_AVAILABLE.equals(donation.getStatus())) {
            throw new IllegalStateException(
                    "This donation is not available");
        }

        if (donation.getExpiryDate() == null
                || !donation.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "This donation has expired or has an invalid expiry date");
        }

        BigDecimal availableQuantity;

        try {
            availableQuantity = new BigDecimal(
                    donation.getQuantity().trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException(
                    "Donation quantity is not a valid number");
        }

        if (availableQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException(
                    "Donation quantity must be greater than zero");
        }

        if (requestedQuantity.compareTo(availableQuantity) > 0) {
            throw new IllegalArgumentException(
                    "Requested quantity cannot exceed available donation quantity");
        }

        // Prevent duplicate pending requests
        boolean alreadyRequested =
                requestRepository.existsByDonationIdAndNgoIdAndStatus(
                        request.getDonationId(),
                        request.getNgoId(),
                        DonationRequest.STATUS_PENDING);

        if (alreadyRequested) {
            throw new IllegalStateException(
                    "This NGO already has a pending request for this donation");
        }

        // Prepare request
        request.setId(null);
        request.setDonorId(donation.getDonorId());
        request.setRequestedQuantity(requestedQuantity.toPlainString());
        request.setDonationId(donation.getId());
        request.setNgoId(ngo.getId());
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

    // Get requests by donation
    public List<DonationRequest> getRequestsByDonation(String donationId) {
        return requestRepository.findByDonationId(donationId);
    }

    // Approve a request
    public DonationRequest approveRequest(String requestId) {

        DonationRequest request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Request not found"));

        if (!DonationRequest.STATUS_PENDING.equals(request.getStatus())) {
            throw new IllegalStateException(
                    "Only pending requests can be approved");
        }

        FoodDonation donation = donationRepository
                .findById(request.getDonationId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Donation not found"));

        if (!FoodDonation.STATUS_AVAILABLE.equals(donation.getStatus())) {
            throw new IllegalStateException(
                    "This donation is no longer available");
        }

        if (donation.getExpiryDate() == null
                || !donation.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "This donation has expired");
        }

        // Approve request and claim donation
        request.setStatus(DonationRequest.STATUS_APPROVED);
        donation.setStatus(FoodDonation.STATUS_CLAIMED);

        requestRepository.save(request);
        donationRepository.save(donation);

        // Automatically create delivery
        deliveryService.createDelivery(request.getId());

        // Reject other pending requests for this donation
        List<DonationRequest> otherRequests =
                requestRepository.findByDonationIdAndStatus(
                        request.getDonationId(),
                        DonationRequest.STATUS_PENDING);

        for (DonationRequest otherRequest : otherRequests) {
            otherRequest.setStatus(DonationRequest.STATUS_REJECTED);
            requestRepository.save(otherRequest);
        }

        return request;
    }

    // Reject a request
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
