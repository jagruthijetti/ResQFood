// When an NGO requests food, this class receives the donation ID, NGO ID, requested quantity and an optional message


package com.aoop.project.dto;

public class DonationRequestDTO {

    private String donationId;
    private String ngoId;
    private String requestedQuantity;
    private String message;

    public DonationRequestDTO() {
    }

    public DonationRequestDTO(String donationId, String ngoId, String requestedQuantity, String message) {
        this.donationId = donationId;
        this.ngoId = ngoId;
        this.requestedQuantity = requestedQuantity;
        this.message = message;
    }

    public String getDonationId() {
        return donationId;
    }

    public void setDonationId(String donationId) {
        this.donationId = donationId;
    }

    public String getNgoId() {
        return ngoId;
    }

    public void setNgoId(String ngoId) {
        this.ngoId = ngoId;
    }

    public String getRequestedQuantity() {
        return requestedQuantity;
    }

    public void setRequestedQuantity(String requestedQuantity) {
        this.requestedQuantity = requestedQuantity;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
