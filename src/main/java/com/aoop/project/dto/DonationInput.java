package com.aoop.project.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record DonationInput(
        @NotBlank @Size(max = 150) String foodName,
        @Size(max = 2000) String description,
        @NotBlank @Pattern(regexp = "[0-9]{1,12}([.][0-9]{1,6})?") @Positive String quantity,
        @NotBlank @Size(max = 80) String foodType,
        @NotBlank @Size(max = 500) String pickupAddress,
        @NotNull @Future LocalDateTime expiryDate) {
}
