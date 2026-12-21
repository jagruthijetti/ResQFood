
package com.aoop.project.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.aoop.project.model.NGO;

public interface NGORepository extends MongoRepository<NGO, String> {

    Optional<NGO> findByUserId(String userId);

    Optional<NGO> findByEmail(String email);

    Optional<NGO> findByRegistrationNumber(String registrationNumber);

    List<NGO> findByCity(String city);

    List<NGO> findByVerificationStatus(String verificationStatus);
}
