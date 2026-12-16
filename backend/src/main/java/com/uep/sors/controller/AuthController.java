package com.uep.sors.controller;

import com.uep.sors.dto.*;
import com.uep.sors.entity.User;
import com.uep.sors.exception.FieldValidationException;
import com.uep.sors.security.CurrentUser;
import com.uep.sors.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {
    private final AuthService authService;
    private final CurrentUser currentUser;

    // ─── Register Step 1 ───────────────────────────────────
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            String message = authService.register(request);
            return ResponseEntity.ok(Map.of("success", true, "message", message));
        } catch (FieldValidationException e) {
            throw e; // answered with the field it belongs to
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ─── Register Step 2 — Verify OTP ──────────────────────
    @PostMapping("/verify-register")
    public ResponseEntity<?> verifyRegister(@RequestBody VerifyOtpRequest request) {
        try {
            String message = authService.verifyRegister(request);
            return ResponseEntity.ok(Map.of("success", true, "message", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ─── Login Step 1 ──────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Map<String, String> result = authService.login(request);
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", true);
            response.put("message", result.get("message"));
            response.put("email", result.get("email"));
            if (result.containsKey("token")) {
                response.put("token", result.get("token"));
                if (result.containsKey("isAdmin")) {
                    response.put("isAdmin", result.get("isAdmin"));
                }
                if (result.containsKey("fullName")) {
                    response.put("fullName", result.get("fullName"));
                }
                if (result.containsKey("studentId")) {
                    response.put("studentId", result.get("studentId"));
                }
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ─── Login Step 2 — Verify OTP ─────────────────────────
    @PostMapping("/verify-login")
    public ResponseEntity<?> verifyLogin(@RequestBody VerifyOtpRequest request) {
        try {
            AuthResponse response = authService.verifyLogin(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ─── Guest Login ───────────────────────────────────────
    @PostMapping("/guest")
    public ResponseEntity<?> guestLogin() {
        try {
            AuthResponse response = authService.guestLogin();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ─── Resend OTP ────────────────────────────────────────
    @PostMapping("/resend-otp")
    public ResponseEntity<?> resendOtp(@RequestBody Map<String, String> body) {
        try {
            String message = authService.resendOtp(body.get("email"), body.get("type"));
            return ResponseEntity.ok(Map.of("success", true, "message", message));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ─── Create officer account (admin only) ─────────────
    /** /create-pio is the old address of the same form, kept so older pages keep working. */
    @PostMapping({"/create-officer", "/create-pio"})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createOfficer(@Valid @RequestBody CreateOfficerRequest request) {
        try {
            String message = authService.createOfficer(request, currentUser.get());
            return ResponseEntity.ok(Map.of("success", true, "message", message));
        } catch (FieldValidationException e) {
            throw e;
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ─── My profile (fills the application form) ─────────
    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me() {
        return new ApiResponse<>(true, "Profile retrieved", profile(currentUser.get()));
    }

    // ─── My Account: update details (e.g. after shifting programs) ──
    @PutMapping("/me")
    public ApiResponse<Map<String, Object>> updateMe(@Valid @RequestBody UpdateProfileRequest request) {
        User updated = authService.updateProfile(currentUser.get(), request);
        return new ApiResponse<>(true, "Your details were saved.", profile(updated));
    }

    // ─── My Account: change password ──────────────────────
    @PutMapping("/me/password")
    public ApiResponse<Object> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(currentUser.get(), request);
        return new ApiResponse<>(true, "Your password was changed.");
    }

    private static Map<String, Object> profile(User u) {
        java.util.Map<String, Object> profile = new java.util.LinkedHashMap<>();
        profile.put("fullName", u.getFullName());
        profile.put("studentId", u.getStudentId());
        profile.put("email", u.getEmail());
        profile.put("program", u.getProgram());
        profile.put("yearLevel", u.getYearLevel());
        profile.put("birthDate", u.getBirthDate());
        profile.put("age", u.getAge());
        profile.put("role", u.getRole().name());
        profile.put("organizationName", u.getOrganization() == null ? null : u.getOrganization().getName());
        return profile;
    }
}