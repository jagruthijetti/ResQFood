
package com.aoop.project.repository;

import com.aoop.project.model.Volunteer;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface VolunteerRepository
        extends MongoRepository<Volunteer, String> {

    Optional<Volunteer> findByUserId(String userId);

    List<Volunteer> findByCity(String city);

    List<Volunteer> findByVerificationStatus(String verificationStatus);

    boolean existsByUserId(String userId);
}
