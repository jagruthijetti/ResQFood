
package com.aoop.project.repository;

import com.aoop.project.model.Delivery;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository
        extends MongoRepository<Delivery, String> {

    List<Delivery> findByStatus(String status);

    List<Delivery> findByVolunteerId(String volunteerId);

    List<Delivery> findByNgoId(String ngoId);

    List<Delivery> findByDonorId(String donorId);

    Optional<Delivery> findByRequestId(String requestId);

    boolean existsByRequestId(String requestId);
}
