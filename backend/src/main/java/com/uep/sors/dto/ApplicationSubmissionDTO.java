package com.uep.sors.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Application form. Only application-specific fields are used: the student's identity
 * (name, student number, email, program, year) comes from the JWT and the users table,
 * so extra fields sent by older frontends are ignored.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ApplicationSubmissionDTO {

    @NotNull(message = "Organization ID is required")
    private Long organizationId;

    @NotBlank(message = "Contact number is required")
    @Pattern(regexp = "^09\\d{9}$", message = "Enter an 11-digit mobile number starting with 09")
    private String contactNumber;

    @NotBlank(message = "Reason for joining is required")
    @Size(min = 10, max = 2000, message = "Reason must be between 10 and 2000 characters")
    private String reasonForJoining;

    @NotBlank(message = "Skills are required")
    @Size(min = 10, max = 2000, message = "Skills must be between 10 and 2000 characters")
    private String skills;

    @Size(max = 2000, message = "Previous experience must not exceed 2000 characters")
    private String previousExperience;

    @Size(max = 500, message = "Facebook link must not exceed 500 characters")
    @Pattern(regexp = "^$|^https?://(www\\.|m\\.|web\\.)?(facebook\\.com|fb\\.com)/\\S+$",
            message = "Paste your Facebook profile link, like https://facebook.com/yourname")
    private String facebookLink;
}
