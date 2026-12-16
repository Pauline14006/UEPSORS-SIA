package com.uep.sors.dto;

import com.uep.sors.validation.DeliverableEmail;
import com.uep.sors.validation.OfficialProgram;
import jakarta.validation.constraints.*;
import lombok.Data;

/** Sign-up form. Each rule reports against its own field so the form can mark exactly what to fix. */
@Data
public class RegisterRequest {

    /** Letters (including ñ and accents), spaces, period, apostrophe and hyphen; first and last name. */
    public static final String NAME_PATTERN = "^[\\p{L}][\\p{L} .'-]*[\\p{L}.]\\s+[\\p{L}][\\p{L} .'-]*$";

    @NotBlank(message = "Enter your full name")
    @Size(max = 100, message = "Full name must be at most 100 characters")
    @Pattern(regexp = NAME_PATTERN, message = "Enter your first and last name using letters only")
    private String fullName;

    @NotBlank(message = "Enter your student ID")
    @Pattern(regexp = "^\\d{6}$", message = "Student ID must be exactly 6 digits")
    private String studentId;

    @NotNull(message = "Enter your age")
    @Min(value = 16, message = "You must be at least 16 years old")
    @Max(value = 60, message = "Age must be 60 or below")
    private Integer age;

    @NotBlank(message = "Choose your program")
    @OfficialProgram
    private String program;

    @NotNull(message = "Choose your year level")
    @Min(value = 1, message = "Choose your year level")
    @Max(value = 6, message = "Choose your year level")
    private Integer yearLevel;

    @NotBlank(message = "Enter your email address")
    @DeliverableEmail
    private String email;

    @NotBlank(message = "Create a password")
    @Size(max = 100, message = "Password must be at most 100 characters")
    private String password;

    @NotBlank(message = "Re-enter your password")
    private String confirmPassword;
}
