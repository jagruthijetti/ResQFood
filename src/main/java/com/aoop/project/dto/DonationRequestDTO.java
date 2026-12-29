package com.aoop.project.dto;

import jakarta.validation.constraints.*;

public record DonationRequestDTO(
        @NotBlank String donationId,
        @NotBlank @Pattern(regexp = "[0-9]{1,12}([.][0-9]{1,6})?") @Positive String requestedQuantity,
        @Size(max = 1000) String message) {
}
