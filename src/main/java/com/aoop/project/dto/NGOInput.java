package com.aoop.project.dto;

import jakarta.validation.constraints.*;

public record NGOInput(
        @NotBlank @Size(max = 150) String organizationName,
        @NotBlank @Size(max = 80) String registrationNumber,
        @NotBlank @Size(max = 120) String contactPerson,
        @NotBlank @Size(max = 500) String address,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Pattern(regexp = "[0-9]{10}") String phone,
        @NotBlank @Email String email) {
}
