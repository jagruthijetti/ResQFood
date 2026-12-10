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
import com.aoop.project.repository.DonationRequestRepository;
import com.aoop.project.repository.FoodDonationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DonationRequestService {

    private final DonationRequestRepository requestRepository;
    private final FoodDonationRepository donationRepository;

    public DonationRequestService(
            DonationRequestRepository requestRepository,
            FoodDonationRepository donationRepository) {

        this.requestRepository = requestRepository;
        this.donationRepository = donationRepository;
    }

    // Submit a food request
    public DonationRequest submitRequest(DonationRequest request) {

        FoodDonation donation = donationRepository
                .findById(request.getDonationId())
                .orElseThrow(() ->
                        new RuntimeException("Donation not found"));

        if (!"AVAILABLE".equals(donation.getStatus())) {
            throw new RuntimeException("Food donation is not available");
        }

        request.setDonorId(donation.getDonorId());
        request.setRequestDate(LocalDateTime.now());
        request.setStatus("PENDING");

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
                        new RuntimeException("Request not found"));

        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("Request is not pending");
        }

        FoodDonation donation = donationRepository
                .findById(request.getDonationId())
                .orElseThrow(() ->
                        new RuntimeException("Donation not found"));

        if (!"AVAILABLE".equals(donation.getStatus())) {
            throw new RuntimeException("Donation is no longer available");
        }

        request.setStatus("APPROVED");
        donation.setStatus("CLAIMED");

        requestRepository.save(request);
        donationRepository.save(donation);

        return request;
    }

    // Reject a request
    public DonationRequest rejectRequest(String requestId) {

        DonationRequest request = requestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Request not found"));

        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("Request is not pending");
        }

        request.setStatus("REJECTED");

        return requestRepository.save(request);
    }
}
