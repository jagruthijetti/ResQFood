package com.aoop.project.repository;

import com.aoop.project.model.FoodDonation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface FoodDonationRepository
        extends MongoRepository<FoodDonation, String> {

    List<FoodDonation> findByStatusAndExpiryDateAfter(String status, LocalDateTime now);

    List<FoodDonation> findByDonorId(String donorId);

    List<FoodDonation> findByFoodType(String foodType);
}
