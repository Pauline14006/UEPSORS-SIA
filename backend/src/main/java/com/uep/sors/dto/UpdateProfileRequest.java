package com.uep.sors.dto;

import com.uep.sors.validation.OfficialProgram;
import com.uep.sors.validation.ValidBirthDate;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * My Account form. Student ID and email are not here: the ID identifies the student and the
 * email receives login codes, so only an administrator changes them. Program, year level and
 * birth date are required for students and PIOs (checked in the service); staff accounts only send a name.
 */
@Data
public class UpdateProfileRequest {

    @NotBlank(message = "Enter your full name")
    @Size(max = 100, message = "Full name must be at most 100 characters")
    @Pattern(regexp = RegisterRequest.NAME_PATTERN, message = "Enter your first and last name using letters only")
    private String fullName;

    @OfficialProgram
    private String program;

    @Min(value = 1, message = "Choose your year level")
    @Max(value = 6, message = "Choose your year level")
    private Integer yearLevel;

    @ValidBirthDate
    private java.time.LocalDate birthDate;
}
