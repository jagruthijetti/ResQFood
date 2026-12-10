//has donor ID, name of the food, description of the food, quantity of food, type of food, pickup address
//expiry date of tehe food, and status of the food donation (available, claimed, expired, etc.)

// represents food that a donor wants to donate
package com.aoop.project.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "food_donations")
public class FoodDonation {

    @Id
    private String id;

    private String donorId;
    private String foodName;
    private String description;
    private String quantity;
    private String foodType;
    private String pickupAddress;
    private LocalDateTime expiryDate;
    private String status;

    public FoodDonation() {
    }

    public FoodDonation(String donorId, String foodName,
                        String description, String quantity,
                        String foodType, String pickupAddress,
                        LocalDateTime expiryDate, String status) {
        this.donorId = donorId;
        this.foodName = foodName;
        this.description = description;
        this.quantity = quantity;
        this.foodType = foodType;
        this.pickupAddress = pickupAddress;
        this.expiryDate = expiryDate;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDonorId() {
        return donorId;
    }

    public void setDonorId(String donorId) {
        this.donorId = donorId;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getFoodType() {
        return foodType;
    }

    public void setFoodType(String foodType) {
        this.foodType = foodType;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
