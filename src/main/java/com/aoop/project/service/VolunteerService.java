package com.aoop.project.service;

import com.aoop.project.dto.VolunteerInput;
import com.aoop.project.model.Volunteer;
import com.aoop.project.repository.VolunteerRepository;
import org.springframework.data.mongodb.core.*;
import org.springframework.data.mongodb.core.query.*;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class VolunteerService {
    private final VolunteerRepository profiles;
    private final MongoTemplate mongo;
    private final CurrentUser current;

    public VolunteerService(VolunteerRepository profiles, CurrentUser current, MongoTemplate mongo) {
        this.mongo = mongo;
        this.profiles = profiles;
        this.current = current;
    }

    public Volunteer create(VolunteerInput input) {
        return profiles.insert(new Volunteer(null, current.id(), input.fullName().trim(),
                input.phone(), input.city().trim(), input.address().trim(),
                input.availability().toUpperCase(Locale.ROOT), input.vehicleType().toUpperCase(Locale.ROOT),
                Volunteer.STATUS_PENDING));
    }

    public Volunteer mine() {
        return profiles.findByUserId(current.id())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Volunteer profile not found"));
    }

    public Volunteer byUser(String userId) {
        current.requireOwner(userId);
        return mine();
    }

    public Volunteer byId(String id) {
        Volunteer profile = mine();
        CurrentUser.requireMatch(profile.getId(), id);
        return profile;
    }

    public List<Volunteer> all() {
        return profiles.findAll();
    }

    public List<Volunteer> byCity(String city) {
        return profiles.findByCity(city);
    }

    public List<Volunteer> byStatus(String status) {
        if (!List.of(Volunteer.STATUS_PENDING, Volunteer.STATUS_APPROVED, Volunteer.STATUS_REJECTED).contains(status)) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid verification status");
        }
        return profiles.findByVerificationStatus(status);
    }

    public Volunteer availability(VolunteerInput.Availability input) {
        Volunteer profile = mine();
        return mongo.findAndModify(Query.query(Criteria.where("id").is(profile.getId())),
                new Update().set("availability", input.availability().toUpperCase(Locale.ROOT)),
                FindAndModifyOptions.options().returnNew(true), Volunteer.class);
    }

    public Volunteer eligible() {
        Volunteer profile = mine();
        if (!Volunteer.STATUS_APPROVED.equals(profile.getVerificationStatus())
                || !"AVAILABLE".equals(profile.getAvailability())) {
            throw new ResponseStatusException(FORBIDDEN, "An approved, available volunteer is required");
        }
        return profile;
    }
}
