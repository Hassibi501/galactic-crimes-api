package org.yearup.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// validation lives here instead of on Profile so register's blank profile still saves
public record UpdateProfileRequest(
        @NotBlank @Size(max = 50) String firstName,
        @NotBlank @Size(max = 50) String lastName,
        @NotBlank @Size(max = 20) String phone,
        @NotBlank @Email @Size(max = 200) String email,
        @NotBlank @Size(max = 200) String address,
        @NotBlank @Size(max = 50) String city,
        @NotBlank @Size(max = 50) String state,
        @NotBlank @Size(max = 20) String zip
) {
}
