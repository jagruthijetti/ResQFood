package com.aoop.project.service;

import com.aoop.project.model.*;
import com.aoop.project.repository.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.mongodb.core.*;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static com.aoop.project.model.Delivery.*;
import static com.aoop.project.model.User.*;
import static org.springframework.http.HttpStatus.*;

@Service
public class DeliveryService {
    private final DeliveryRepository deliveries;
    private final NGORepository ngos;
    private final VolunteerService volunteers;
    private final CurrentUser current;
    private final MongoTemplate mongo;

    public DeliveryService(DeliveryRepository deliveries, NGORepository ngos, VolunteerService volunteers,
            CurrentUser current, MongoTemplate mongo) {
        this.deliveries = deliveries;
        this.ngos = ngos;
        this.volunteers = volunteers;
        this.current = current;
        this.mongo = mongo;
    }

    // Called only from the approval transaction.
    void createDelivery(DonationRequest request, FoodDonation donation) {
        NGO ngo = ngos.findById(request.getNgoId())
                .filter(n -> NGO.STATUS_APPROVED.equals(n.getVerificationStatus()))
                .orElseThrow(() -> new ResponseStatusException(CONFLICT, "Receiving NGO is unavailable"));
        if (!DonationRequest.STATUS_APPROVED.equals(request.getStatus())
                || !FoodDonation.STATUS_CLAIMED.equals(donation.getStatus())) {
            throw new ResponseStatusException(CONFLICT, "An approved request and claimed donation are required");
        }
        Delivery delivery = new Delivery();
        delivery.setRequestId(request.getId());
        delivery.setDonationId(donation.getId());
        delivery.setDonorId(donation.getDonorId());
        delivery.setNgoId(ngo.getId());
        delivery.setPickupAddress(donation.getPickupAddress());
        delivery.setDeliveryAddress(ngo.getAddress());
        delivery.setStatus(STATUS_AVAILABLE);
        deliveries.insert(delivery);
    }

    public List<Delivery> available() {
        volunteers.eligible();
        return deliveries.findByStatus(STATUS_AVAILABLE);
    }

    private String owner() {
        return switch (current.role()) {
            case ROLE_DONOR -> current.id();
            case ROLE_NGO -> ngos.findByUserId(current.id()).orElseThrow(() ->
                    new ResponseStatusException(NOT_FOUND, "NGO profile not found")).getId();
            case ROLE_VOLUNTEER -> volunteers.mine().getId();
            default -> throw new ResponseStatusException(FORBIDDEN);
        };
    }

    public List<Delivery> mine(String supplied) {
        String id = owner();
        if (supplied != null) {
            CurrentUser.requireMatch(id, supplied);
        }
        return switch (current.role()) {
            case ROLE_DONOR -> deliveries.findByDonorId(id);
            case ROLE_NGO -> deliveries.findByNgoId(id);
            case ROLE_VOLUNTEER -> deliveries.findByVolunteerId(id);
            default -> throw new ResponseStatusException(FORBIDDEN);
        };
    }

    private Delivery find(String id) {
        return deliveries.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Delivery not found"));
    }

    public Delivery get(String id) {
        Delivery delivery = find(id);
        String related = switch (current.role()) {
            case ROLE_DONOR -> delivery.getDonorId();
            case ROLE_NGO -> delivery.getNgoId();
            case ROLE_VOLUNTEER -> delivery.getVolunteerId();
            default -> throw new ResponseStatusException(FORBIDDEN);
        };
        CurrentUser.requireMatch(owner(), related);
        return delivery;
    }

    private String volunteerId(String supplied, boolean accepting) {
        Volunteer profile = accepting ? volunteers.eligible() : volunteers.mine();
        if (!Volunteer.STATUS_APPROVED.equals(profile.getVerificationStatus())) {
            throw new ResponseStatusException(FORBIDDEN);
        }
        if (supplied != null) {
            CurrentUser.requireMatch(profile.getId(), supplied);
        }
        return profile.getId();
    }

    public Delivery accept(String id, String supplied) {
        String volunteer = volunteerId(supplied, true);
        return change(id, null, STATUS_AVAILABLE, new Update().set("volunteerId", volunteer)
                .set("status", STATUS_ASSIGNED).set("assignedDate", LocalDateTime.now()));
    }

    public Delivery pickup(String id, String supplied) {
        return change(id, volunteerId(supplied, false), STATUS_ASSIGNED,
                new Update().set("status", STATUS_PICKED_UP).set("pickupDate", LocalDateTime.now()));
    }

    public Delivery transit(String id, String supplied) {
        return change(id, volunteerId(supplied, false), STATUS_PICKED_UP,
                new Update().set("status", STATUS_IN_TRANSIT));
    }

    @Transactional
    public Delivery complete(String id, String supplied) {
        Delivery delivery = change(id, volunteerId(supplied, false), STATUS_IN_TRANSIT,
                new Update().set("status", STATUS_DELIVERED).set("deliveredDate", LocalDateTime.now()));
        var query = Query.query(Criteria.where("id").is(delivery.getDonationId())
                .and("status").is(FoodDonation.STATUS_CLAIMED));
        if (mongo.updateFirst(query, new Update().set("status", FoodDonation.STATUS_COMPLETED),
                FoodDonation.class).getModifiedCount() != 1) {
            throw new ResponseStatusException(CONFLICT, "Donation is not claimed");
        }
        return delivery;
    }

    private Delivery change(String id, String volunteerId, String expected, Update update) {
        Query query = Query.query(Criteria.where("id").is(id).and("volunteerId").is(volunteerId)
                .and("status").is(expected));
        Delivery result = mongo.findAndModify(query, update, FindAndModifyOptions.options().returnNew(true), Delivery.class);
        if (result == null) {
            Delivery existing = find(id);
            if (volunteerId != null && existing.getVolunteerId() != null) {
                CurrentUser.requireMatch(volunteerId, existing.getVolunteerId());
            }
            throw new ResponseStatusException(CONFLICT, "Delivery unavailable or invalid transition");
        }
        return result;
    }
}
