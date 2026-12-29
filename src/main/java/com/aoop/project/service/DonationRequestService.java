package com.aoop.project.service;

import com.aoop.project.dto.DonationRequestDTO;
import com.aoop.project.model.*;
import com.aoop.project.repository.DonationRequestRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static com.aoop.project.model.DonationRequest.*;
import static org.springframework.http.HttpStatus.*;

@Service
public class DonationRequestService {
    private final DonationRequestRepository requests;
    private final FoodDonationService donations;
    private final NGOService ngos;
    private final DeliveryService deliveries;
    private final CurrentUser current;

    public DonationRequestService(DonationRequestRepository requests, FoodDonationService donations,
            NGOService ngos, DeliveryService deliveries, CurrentUser current) {
        this.requests = requests;
        this.donations = donations;
        this.ngos = ngos;
        this.deliveries = deliveries;
        this.current = current;
    }

    @Transactional
    public DonationRequest submit(DonationRequestDTO input) {
        NGO ngo = ngos.mine();
        if (!NGO.STATUS_APPROVED.equals(ngo.getVerificationStatus())) {
            throw new ResponseStatusException(FORBIDDEN, "NGO verification required");
        }
        FoodDonation donation = donations.reserveForRequest(input.donationId(), false);
        checkQuantity(input.requestedQuantity(), donation.getQuantity());
        DonationRequest request = new DonationRequest();
        request.setDonationId(donation.getId());
        request.setDonorId(donation.getDonorId());
        request.setNgoId(ngo.getId());
        request.setRequestedQuantity(input.requestedQuantity());
        request.setMessage(input.message());
        request.setRequestDate(LocalDateTime.now());
        request.setStatus(STATUS_PENDING);
        return requests.insert(request);
    }

    private void checkQuantity(String quantity, String available) {
        try {
            BigDecimal amount = new BigDecimal(quantity);
            if (amount.signum() <= 0 || amount.compareTo(new BigDecimal(available)) > 0) {
                throw new ResponseStatusException(BAD_REQUEST, "Requested quantity exceeds donation or is not positive");
            }
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(CONFLICT, "Stored quantity is invalid");
        }
    }

    public List<DonationRequest> mine() {
        return User.ROLE_DONOR.equals(current.role()) ? requests.findByDonorId(current.id())
                : requests.findByNgoId(ngos.mine().getId());
    }

    public List<DonationRequest> byNgo(String id) {
        CurrentUser.requireMatch(ngos.mine().getId(), id);
        return requests.findByNgoId(id);
    }

    public List<DonationRequest> byDonor(String id) {
        current.requireOwner(id);
        return requests.findByDonorId(id);
    }

    public List<DonationRequest> byDonation(String id) {
        return requests.findByDonationId(donations.get(id).getId());
    }

    private DonationRequest pending(String id) {
        var request = requests.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        current.requireOwner(request.getDonorId());
        if (!STATUS_PENDING.equals(request.getStatus())) {
            throw new ResponseStatusException(CONFLICT, "Request already decided");
        }
        return request;
    }

    @Transactional
    public DonationRequest approve(String id) {
        DonationRequest request = pending(id);
        FoodDonation donation = donations.reserveForRequest(request.getDonationId(), true);
        current.requireOwner(donation.getDonorId());
        checkQuantity(request.getRequestedQuantity(), donation.getQuantity());
        request.setStatus(STATUS_APPROVED);
        requests.save(request);
        deliveries.createDelivery(request, donation);
        donations.rejectPending(List.of(donation.getId()));
        return request;
    }

    @Transactional
    public DonationRequest reject(String id) {
        DonationRequest request = pending(id);
        current.requireOwner(donations.get(request.getDonationId()).getDonorId());
        request.setStatus(STATUS_REJECTED);
        return requests.save(request);
    }
}
