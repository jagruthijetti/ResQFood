// manages food requests submitted by the NGOs

package com.aoop.project.repository;

import com.aoop.project.model.DonationRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DonationRequestRepository
        extends MongoRepository<DonationRequest, String> {

    List<DonationRequest> findByNgoId(String ngoId);

    List<DonationRequest> findByDonorId(String donorId);

    List<DonationRequest> findByDonationId(String donationId);

    List<DonationRequest> findByStatus(String status);
}
