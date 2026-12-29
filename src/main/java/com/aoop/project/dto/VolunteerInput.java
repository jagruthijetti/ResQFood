package com.aoop.project.dto;

import jakarta.validation.constraints.*;

public record VolunteerInput(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Pattern(regexp = "[0-9]{10}") String phone,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Size(max = 500) String address,
        @NotBlank @Pattern(regexp = "(?i)AVAILABLE|UNAVAILABLE") String availability,
        @NotBlank @Pattern(regexp = "(?i)BICYCLE|MOTORCYCLE|CAR|VAN|NONE") String vehicleType) {

    public record Availability(@NotBlank @Pattern(regexp = "(?i)AVAILABLE|UNAVAILABLE") String availability) {
    }
}
