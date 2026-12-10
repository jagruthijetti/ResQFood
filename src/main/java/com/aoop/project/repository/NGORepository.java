// help find and manage registered NGOs


package com.aoop.project.repository;

import com.aoop.project.model.NGO;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;
import java.util.List;

public interface NGORepository extends MongoRepository<NGO, String> {

    Optional<NGO> findByUserId(String userId);

    Optional<NGO> findByEmail(String email);

    List<NGO> findByCity(String city);
}

