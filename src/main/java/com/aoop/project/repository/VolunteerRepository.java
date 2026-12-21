
package com.aoop.project.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.aoop.project.model.Volunteer;

public interface VolunteerRepository
        extends MongoRepository<Volunteer, String> {

    Optional<Volunteer> findByUserId(String userId);

    List<Volunteer> findByCity(String city);

    List<Volunteer> findByVerificationStatus(String verificationStatus);

    boolean existsByUserId(String userId);

}
