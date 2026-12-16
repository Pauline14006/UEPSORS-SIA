package com.uep.sors.dto;

import com.uep.sors.validation.DeliverableEmail;
import com.uep.sors.validation.OfficialProgram;
import jakarta.validation.constraints.*;
import lombok.Data;

/** Admin form for an organization's officer account (PIO, or Editor-in-Chief for a publication); same field rules as sign-up. */
@Data
public class CreateOfficerRequest {

    @NotBlank(message = "Enter the full name")
    @Size(max = 100, message = "Full name must be at most 100 characters")
    @Pattern(regexp = RegisterRequest.NAME_PATTERN, message = "Enter a first and last name using letters only")
    private String fullName;

    @NotBlank(message = "Enter the student ID")
    @Pattern(regexp = "^\\d{6}$", message = "Student ID must be exactly 6 digits")
    private String studentId;

    @NotNull(message = "Enter the age")
    @Min(value = 16, message = "Must be at least 16 years old")
    @Max(value = 60, message = "Age must be 60 or below")
    private Integer age;

    @NotBlank(message = "Choose the program")
    @OfficialProgram
    private String program;

    @NotNull(message = "Choose the year level")
    @Min(value = 1, message = "Choose the year level")
    @Max(value = 6, message = "Choose the year level")
    private Integer yearLevel;

    @NotBlank(message = "Enter the email address")
    @DeliverableEmail
    private String email;

    @NotBlank(message = "Create a password")
    @Size(max = 100, message = "Password must be at most 100 characters")
    private String password;

    @NotNull(message = "Choose the organization")
    private Long organizationId;
}
