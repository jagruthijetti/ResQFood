package com.aoop.project.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.aoop.project.model.DonationRequest;

public interface DonationRequestRepository
        extends MongoRepository<DonationRequest, String> {

    List<DonationRequest> findByStatus(String status);

    List<DonationRequest> findByNgoId(String ngoId);

    List<DonationRequest> findByDonorId(String donorId);

    List<DonationRequest> findByDonationId(String donationId);

    boolean existsByDonationId(String donationId);

    boolean existsByDonationIdAndStatus(String donationId, String status);

    boolean existsByDonationIdAndNgoIdAndStatus(
            String donationId,
            String ngoId,
            String status
    );

    List<DonationRequest> findByDonationIdAndStatus(
            String donationId,
            String status
    );
}