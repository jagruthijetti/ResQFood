
package com.aoop.project.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "volunteers")
public class Volunteer {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    public static final String VERIFICATION_PENDING = STATUS_PENDING;
    public static final String VERIFICATION_APPROVED = STATUS_APPROVED;
    public static final String VERIFICATION_REJECTED = STATUS_REJECTED;

    @Id
    private String id;

    private String userId;
    private String fullName;
    private String phone;
    private String city;
    private String address;
    private String availability;
    private String vehicleType;
    private String verificationStatus;

    public Volunteer() {
    }

    public Volunteer(String id, String userId, String fullName,
            String phone, String city, String address,
            String availability, String vehicleType,
            String verificationStatus) {

        this.id = id;
        this.userId = userId;
        this.fullName = fullName;
        this.phone = phone;
        this.city = city;
        this.address = address;
        this.availability = availability;
        this.vehicleType = vehicleType;
        this.verificationStatus = verificationStatus;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
}
