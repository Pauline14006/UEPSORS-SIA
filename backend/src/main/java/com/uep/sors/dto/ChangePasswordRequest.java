package com.uep.sors.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChangePasswordRequest {

    @NotBlank(message = "Enter your current password")
    private String currentPassword;

    @NotBlank(message = "Create a new password")
    @Size(max = 100, message = "Password must be at most 100 characters")
    private String newPassword;

    @NotBlank(message = "Re-enter your new password")
    private String confirmPassword;
}
