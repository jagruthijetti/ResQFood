package com.aoop.project.service;

import com.aoop.project.dto.DonationInput;
import com.aoop.project.model.*;
import com.aoop.project.repository.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.mongodb.core.*;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static com.aoop.project.model.FoodDonation.*;
import static org.springframework.http.HttpStatus.*;

@Service
public class FoodDonationService {
    private final FoodDonationRepository donations;
    private final DonationRequestRepository requests;
    private final NGOService ngos;
    private final CurrentUser current;
    private final MongoTemplate mongo;

    public FoodDonationService(FoodDonationRepository donations, DonationRequestRepository requests,
            NGOService ngos, CurrentUser current, MongoTemplate mongo) {
        this.donations = donations;
        this.requests = requests;
        this.ngos = ngos;
        this.current = current;
        this.mongo = mongo;
    }

    private FoodDonation fromInput(String id, DonationInput input) {
        return new FoodDonation(id, current.id(), input.foodName().trim(), input.description(),
                input.quantity(), input.foodType().trim(), input.pickupAddress().trim(),
                input.expiryDate(), STATUS_AVAILABLE);
    }

    public FoodDonation addDonation(DonationInput input) {
        return donations.insert(fromInput(null, input));
    }

    public List<FoodDonation> available() {
        return donations.findByStatusAndExpiryDateAfter(STATUS_AVAILABLE, LocalDateTime.now());
    }

    public List<FoodDonation> byDonor(String donorId) {
        current.requireOwner(donorId);
        return donations.findByDonorId(donorId).stream().map(this::effectiveStatus).toList();
    }

    public List<FoodDonation> mine() {
        return byDonor(current.id());
    }

    public List<FoodDonation> received() {
        String ngoId = ngos.mine().getId();
        var ids = requests.findByNgoId(ngoId).stream()
                .filter(r -> DonationRequest.STATUS_APPROVED.equals(r.getStatus()))
                .map(DonationRequest::getDonationId).toList();
        return donations.findAllById(ids).stream().filter(d -> STATUS_COMPLETED.equals(d.getStatus())).toList();
    }

    public FoodDonation get(String id) {
        FoodDonation donation = effectiveStatus(donations.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Donation not found")));
        if (User.ROLE_NGO.equals(current.role())) {
            if (!STATUS_AVAILABLE.equals(donation.getStatus()) && !requests.existsByDonationIdAndNgoIdAndStatus(
                    donation.getId(), ngos.mine().getId(), DonationRequest.STATUS_APPROVED)) {
                throw new ResponseStatusException(FORBIDDEN);
            }
        } else {
            current.requireOwner(donation.getDonorId());
        }
        return donation;
    }

    public FoodDonation effectiveStatus(FoodDonation donation) {
        if (STATUS_AVAILABLE.equals(donation.getStatus()) && (donation.getExpiryDate() == null
                || !donation.getExpiryDate().isAfter(LocalDateTime.now()))) {
            donation.setStatus(STATUS_EXPIRED);
        }
        return donation;
    }

    private FoodDonation editable(String id) {
        FoodDonation donation = get(id);
        current.requireOwner(donation.getDonorId());
        if (!STATUS_AVAILABLE.equals(donation.getStatus())) {
            throw new ResponseStatusException(CONFLICT, "Donation is no longer available");
        }
        return donation;
    }

    @Transactional
    public FoodDonation update(String id, DonationInput input) {
        var donation = editable(id);
        if (requests.existsByDonationIdAndStatus(donation.getId(), DonationRequest.STATUS_PENDING)) {
            throw new ResponseStatusException(CONFLICT, "Resolve pending requests before editing");
        }
        return donations.save(fromInput(donation.getId(), input));
    }

    @Transactional
    public void delete(String id) {
        var donation = editable(id);
        if (requests.existsByDonationId(donation.getId())) {
            throw new ResponseStatusException(CONFLICT, "Donations with request history cannot be deleted");
        }
        donations.delete(donation);
    }

    // Every submission writes the donation, serializing it with edits, deletion, expiry and approval.
    FoodDonation reserveForRequest(String id, boolean claim) {
        var query = Query.query(Criteria.where("id").is(id).and("status").is(STATUS_AVAILABLE)
                .and("expiryDate").gt(LocalDateTime.now()));
        Update update = new Update().inc("requestRevision", 1);
        if (claim) {
            update.set("status", STATUS_CLAIMED);
        }
        FoodDonation donation = mongo.findAndModify(query, update,
                FindAndModifyOptions.options().returnNew(true), FoodDonation.class);
        if (donation == null) {
            throw new ResponseStatusException(donations.existsById(id) ? CONFLICT : NOT_FOUND,
                    "Donation missing or unavailable");
        }
        return donation;
    }

    @Scheduled(fixedDelayString = "${app.expiry.interval:60000}", initialDelayString = "${app.expiry.initial-delay:15000}")
    @Transactional
    public void expireDonations() {
        var query = Query.query(Criteria.where("status").is(STATUS_AVAILABLE).orOperator(
                Criteria.where("expiryDate").lte(LocalDateTime.now()), Criteria.where("expiryDate").is(null)))
                .limit(500);
        var ids = mongo.find(query, FoodDonation.class).stream().map(FoodDonation::getId).toList();
        if (ids.isEmpty()) {
            return;
        }
        mongo.updateMulti(Query.query(Criteria.where("id").in(ids)),
                new Update().set("status", STATUS_EXPIRED), FoodDonation.class);
        rejectPending(ids);
    }

    void rejectPending(List<String> ids) {
        mongo.updateMulti(Query.query(Criteria.where("donationId").in(ids)
                        .and("status").is(DonationRequest.STATUS_PENDING)),
                new Update().set("status", DonationRequest.STATUS_REJECTED), DonationRequest.class);
    }
}
