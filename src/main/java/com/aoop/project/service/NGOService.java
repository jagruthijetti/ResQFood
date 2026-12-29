package com.aoop.project.service;

import com.aoop.project.dto.NGOInput;
import com.aoop.project.model.NGO;
import com.aoop.project.repository.NGORepository;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class NGOService {
    private final NGORepository profiles;
    private final CurrentUser current;

    public NGOService(NGORepository profiles, CurrentUser current) {
        this.profiles = profiles;
        this.current = current;
    }

    public NGO create(NGOInput input) {
        return profiles.insert(new NGO(null, current.id(), input.organizationName().trim(),
                input.registrationNumber().trim().toUpperCase(Locale.ROOT), input.contactPerson().trim(),
                input.address().trim(), input.city().trim(), input.phone(),
                input.email().trim().toLowerCase(Locale.ROOT), NGO.STATUS_PENDING));
    }

    public NGO mine() {
        return profiles.findByUserId(current.id())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "NGO profile not found"));
    }

    public NGO byUser(String userId) {
        current.requireOwner(userId);
        return mine();
    }

    public NGO byId(String id) {
        NGO profile = mine();
        CurrentUser.requireMatch(profile.getId(), id);
        return profile;
    }

    public List<NGO> all() {
        return profiles.findAll();
    }

    public List<NGO> byCity(String city) {
        return profiles.findByCity(city);
    }

    public List<NGO> byStatus(String status) {
        if (!List.of(NGO.STATUS_PENDING, NGO.STATUS_APPROVED, NGO.STATUS_REJECTED).contains(status)) {
            throw new ResponseStatusException(BAD_REQUEST, "Invalid verification status");
        }
        return profiles.findByVerificationStatus(status);
    }
}
