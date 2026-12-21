
package com.aoop.project.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "ngos")
public class NGO {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    // Compatibility constants used by existing services
    public static final String VERIFICATION_PENDING = STATUS_PENDING;
    public static final String VERIFICATION_APPROVED = STATUS_APPROVED;
    public static final String VERIFICATION_REJECTED = STATUS_REJECTED;

    @Id
    private String id;

    private String userId;
    private String organizationName;
    private String registrationNumber;
    private String contactPerson;
    private String address;
    private String city;
    private String phone;
    private String email;
    private String verificationStatus;

    public NGO() {
    }

    public NGO(String id, String userId, String organizationName,
            String registrationNumber, String contactPerson,
            String address, String city, String phone,
            String email, String verificationStatus) {
        this.id = id;
        this.userId = userId;
        this.organizationName = organizationName;
        this.registrationNumber = registrationNumber;
        this.contactPerson = contactPerson;
        this.address = address;
        this.city = city;
        this.phone = phone;
        this.email = email;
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

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
}
