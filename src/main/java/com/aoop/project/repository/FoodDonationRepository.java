// help manage food donations stored in MongoDB


package com.aoop.project.repository;

import com.aoop.project.model.FoodDonation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface FoodDonationRepository
        extends MongoRepository<FoodDonation, String> {

    List<FoodDonation> findByStatus(String status);

    List<FoodDonation> findByDonorId(String donorId);

    List<FoodDonation> findByFoodType(String foodType);
}
