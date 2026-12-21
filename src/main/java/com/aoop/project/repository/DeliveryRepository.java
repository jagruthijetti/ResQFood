
package com.aoop.project.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.aoop.project.model.Delivery;

public interface DeliveryRepository
        extends MongoRepository<Delivery, String> {

    List<Delivery> findByStatus(String status);

    List<Delivery> findByVolunteerId(String volunteerId);

    List<Delivery> findByNgoId(String ngoId);

    List<Delivery> findByDonorId(String donorId);

    Optional<Delivery> findByRequestId(String requestId);

    boolean existsByRequestId(String requestId);
}
