package com.aoop.project.service;

import com.aoop.project.dto.UserResponse;
import com.aoop.project.model.*;
import com.aoop.project.repository.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.mongodb.core.*;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class AdminService {
    private final NGORepository ngos;
    private final VolunteerRepository volunteers;
    private final FoodDonationService donations;
    private final MongoTemplate mongo;

    public AdminService(NGORepository ngos, VolunteerRepository volunteers, FoodDonationService donations,
            MongoTemplate mongo) {
        this.ngos = ngos;
        this.volunteers = volunteers;
        this.donations = donations;
        this.mongo = mongo;
    }

    public List<NGO> getAllNGOs() {
        return ngos.findAll();
    }

    public List<Volunteer> getAllVolunteers() {
        return volunteers.findAll();
    }

    public List<NGO> getPendingNGOs() {
        return ngos.findByVerificationStatus(NGO.STATUS_PENDING);
    }

    public List<Volunteer> getPendingVolunteers() {
        return volunteers.findByVerificationStatus(Volunteer.STATUS_PENDING);
    }

    public NGO approveNGO(String id) {
        return decide(id, NGO.class, NGO.STATUS_APPROVED);
    }

    public NGO rejectNGO(String id) {
        return decide(id, NGO.class, NGO.STATUS_REJECTED);
    }

    public Volunteer approveVolunteer(String id) {
        return decide(id, Volunteer.class, Volunteer.STATUS_APPROVED);
    }

    public Volunteer rejectVolunteer(String id) {
        return decide(id, Volunteer.class, Volunteer.STATUS_REJECTED);
    }

    private <T> T decide(String id, Class<T> type, String decision) {
        var query = Query.query(Criteria.where("id").is(id).and("verificationStatus").is("PENDING"));
        T result = mongo.findAndModify(query, new Update().set("verificationStatus", decision),
                FindAndModifyOptions.options().returnNew(true), type);
        if (result == null) {
            throw new ResponseStatusException(mongo.findById(id, type) == null ? NOT_FOUND : CONFLICT,
                    "No pending profile found");
        }
        return result;
    }

    public List<UserResponse> users() {
        return mongo.findAll(User.class).stream().map(UserResponse::from).toList();
    }

    public List<FoodDonation> donations() {
        return mongo.findAll(FoodDonation.class).stream().map(donations::effectiveStatus).toList();
    }

    public List<DonationRequest> requests() {
        return mongo.findAll(DonationRequest.class);
    }

    public List<Delivery> deliveries() {
        return mongo.findAll(Delivery.class);
    }

    private long count(Class<?> type, String field, String value) {
        return mongo.count(Query.query(Criteria.where(field).is(value)), type);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> statistics() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("totalDonors", count(User.class, "role", User.ROLE_DONOR));
        stats.put("totalNgos", count(User.class, "role", User.ROLE_NGO));
        stats.put("totalVolunteers", count(User.class, "role", User.ROLE_VOLUNTEER));
        stats.put("pendingNgoVerifications", count(NGO.class, "verificationStatus", NGO.STATUS_PENDING));
        stats.put("pendingVolunteerVerifications", count(Volunteer.class, "verificationStatus", Volunteer.STATUS_PENDING));
        long listed = count(FoodDonation.class, "status", FoodDonation.STATUS_AVAILABLE);
        long available = mongo.count(Query.query(Criteria.where("status").is(FoodDonation.STATUS_AVAILABLE)
                .and("expiryDate").gt(java.time.LocalDateTime.now())), FoodDonation.class);
        stats.put("totalDonations", mongo.count(new Query(), FoodDonation.class));
        stats.put("availableDonations", available);
        stats.put("claimedDonations", count(FoodDonation.class, "status", FoodDonation.STATUS_CLAIMED));
        stats.put("completedDonations", count(FoodDonation.class, "status", FoodDonation.STATUS_COMPLETED));
        stats.put("expiredDonations", count(FoodDonation.class, "status", FoodDonation.STATUS_EXPIRED) + listed - available);
        stats.put("pendingRequests", count(DonationRequest.class, "status", DonationRequest.STATUS_PENDING));
        stats.put("activeDeliveries", mongo.count(Query.query(Criteria.where("status").in(Delivery.STATUS_AVAILABLE,
                Delivery.STATUS_ASSIGNED, Delivery.STATUS_PICKED_UP, Delivery.STATUS_IN_TRANSIT)), Delivery.class));
        stats.put("completedDeliveries", count(Delivery.class, "status", Delivery.STATUS_DELIVERED));
        return stats;
    }
}
