package com.uep.sors.service;

import com.uep.sors.exception.FieldValidationException;
import com.uep.sors.dto.*;
import com.uep.sors.entity.Organization;
import com.uep.sors.entity.OtpCode;
import com.uep.sors.entity.OtpCode.OtpType;
import com.uep.sors.entity.Role;
import com.uep.sors.entity.User;
import com.uep.sors.messaging.AuditLogger;
import com.uep.sors.messaging.EventPublisher;
import com.uep.sors.repository.OrganizationRepository;
import com.uep.sors.repository.OtpRepository;
import com.uep.sors.repository.UserRepository;
import com.uep.sors.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDateTime;
import java.security.SecureRandom;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    // Switch to enable/disable 2FA (OTP via email) during login
    public static final boolean TWO_FA_ENABLED = true;

    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final EventPublisher eventPublisher;
    private final OrganizationRepository organizationRepository;
    private final AuditLogger auditLogger;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Value("${DEMO_SKIP_OTP_EMAILS:}")
    private String demoSkipOtpEmails;

    private boolean isDemoNoOtp(String email) {
        if (demoSkipOtpEmails == null || demoSkipOtpEmails.isBlank())
            return false;
        for (String e : demoSkipOtpEmails.split(",")) {
            if (e.trim().equalsIgnoreCase(email))
                return true;
        }
        return false;
    }

    // ─── Password Validation ───────────────────────────────
    private void validatePassword(String password) {
        if (password.length() < 8)
            throw new FieldValidationException("password", "Password must be at least 8 characters");
        if (!password.matches(".*[A-Z].*"))
            throw new FieldValidationException("password", "Add at least one uppercase letter");
        if (!password.matches(".*[0-9].*"))
            throw new FieldValidationException("password", "Add at least one number");
        if (!password.matches(".*[^A-Za-z0-9].*"))
            throw new FieldValidationException("password", "Add at least one special character, like ! or @");
    }

    // ─── OTP Generator ─────────────────────────────────────
    private String generateOTP() {
        return String.format("%06d", RANDOM.nextInt(1000000));
    }

    // ─── Save OTP to DB ────────────────────────────────────
    private void saveAndSendOTP(String email, OtpType type) {
        // Invalidate old OTPs
        otpRepository.invalidateAll(email, type);

        String code = generateOTP();

        OtpCode otp = new OtpCode();
        otp.setEmail(email);
        otp.setCode(code);
        otp.setType(type);
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        otp.setUsed(false);
        otpRepository.save(otp);

        // Asynchronous: queued on RabbitMQ, or sent directly with retries when the broker is unavailable.
        if (!eventPublisher.publishEmail(EmailTemplates.otp(email, code, type.name()))) {
            log.error("OTP email to {} could not be delivered", email);
            throw new RuntimeException("Failed to send OTP email. Please try again.");
        }
    }

    // ─── REGISTER Step 1 ───────────────────────────────────
    public String register(RegisterRequest request) {
        // Format rules (name, student ID, age, program, year, email) are checked by @Valid on RegisterRequest.
        String normalizedEmail = request.getEmail().toLowerCase().trim();
        request.setFullName(request.getFullName().trim().replaceAll("\\s+", " "));
        request.setStudentId(request.getStudentId().trim());
        request.setProgram(request.getProgram().trim());

        validatePassword(request.getPassword());
        if (!request.getPassword().equals(request.getConfirmPassword()))
            throw new FieldValidationException("confirmPassword", "Passwords do not match");

        java.util.Optional<User> existingByEmail = userRepository.findByEmail(normalizedEmail);

        // Same email retry — update details and resend OTP
        if (existingByEmail.isPresent()) {
            User existing = existingByEmail.get();
            if (existing.getIsVerified())
                throw new FieldValidationException("email", "This email is already registered. Log in instead");
            userRepository.findByStudentId(request.getStudentId())
                    .filter(other -> !other.getId().equals(existing.getId()))
                    .ifPresent(other -> { throw new FieldValidationException("studentId", "This student ID is already registered"); });

            // Update fields in case the user corrected a typo
            existing.setFullName(request.getFullName());
            existing.setStudentId(request.getStudentId());
            existing.setBirthDate(request.getBirthDate());
            existing.setProgram(request.getProgram());
            existing.setYearLevel(request.getYearLevel());
            existing.setPassword(passwordEncoder.encode(request.getPassword()));
            userRepository.save(existing);

            saveAndSendOTP(normalizedEmail, OtpType.REGISTER);
            return "Registration successful! Check your email for the verification code.";
        }

        // Student ID check — if it belongs to an unverified account, clean it up
        java.util.Optional<User> existingByStudentId = userRepository.findByStudentId(request.getStudentId());
        if (existingByStudentId.isPresent()) {
            User existing = existingByStudentId.get();
            if (existing.getIsVerified())
                throw new FieldValidationException("studentId", "This student ID is already registered");
            // Stale unverified record from a failed previous attempt — remove it
            userRepository.delete(existing);
        }

        // Fresh registration
        User user = new User();
        user.setFullName(request.getFullName());
        user.setStudentId(request.getStudentId());
        user.setBirthDate(request.getBirthDate());
        user.setProgram(request.getProgram());
        user.setYearLevel(request.getYearLevel());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);
        user.setIsVerified(false);
        userRepository.save(user);

        // Send OTP
        try {
            saveAndSendOTP(normalizedEmail, OtpType.REGISTER);
        } catch (Exception e) {
            userRepository.delete(user); // Rollback user if email fails
            throw e;
        }
        return "Registration successful! Check your email for the verification code.";
    }

    // ─── REGISTER Step 2 — Verify OTP ──────────────────────
    public String verifyRegister(VerifyOtpRequest request) {
        OtpCode otp = otpRepository
                .findLatestValid(request.getEmail().toLowerCase().trim(), OtpType.REGISTER)
                .orElseThrow(() -> new RuntimeException("Invalid or expired OTP."));

        if (!otp.getCode().equals(request.getOtp()))
            throw new RuntimeException("Invalid or expired OTP.");

        otp.setUsed(true);
        otpRepository.save(otp);

        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new RuntimeException("User not found."));
        user.setIsVerified(true);
        userRepository.save(user);

        return "Email verified! You can now log in.";
    }

    // ─── LOGIN Step 1 ──────────────────────────────────────
    public Map<String, String> login(LoginRequest request) {
        User user;

        // Allow login by student ID or email
        if (request.getEmail().contains("@")) {
            user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                    .orElseThrow(() -> new RuntimeException("Invalid credentials."));
        } else {
            user = userRepository.findByStudentId(request.getEmail().trim())
                    .orElseThrow(() -> new RuntimeException("Invalid credentials."));
        }

        if (!user.getIsVerified())
            throw new RuntimeException("Please verify your email first.");

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword()))
            throw new RuntimeException("Invalid credentials.");

        // Skip OTP for admin — return token directly
        if (user.getRole() == Role.ADMIN) {
            String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getOrganizationId());
            return Map.of(
                    "message", "Admin login successful.",
                    "email", user.getEmail(),
                    "isAdmin", "true",
                    "token", token);
        }

        // Skip OTP if 2FA is disabled globally
        // Demo accounts (made-up inboxes) and the DEMO_SKIP_OTP_EMAILS list sign in without a code.
        if (!TWO_FA_ENABLED || Boolean.TRUE.equals(user.getDemoAccount()) || isDemoNoOtp(user.getEmail())) {
            String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getOrganizationId());
            return Map.of(
                    "message", "Login successful.",
                    "email", user.getEmail(),
                    "token", token,
                    "fullName", user.getFullName() != null ? user.getFullName() : "",
                    "studentId", user.getStudentId() != null ? user.getStudentId() : "");
        }

        saveAndSendOTP(user.getEmail(), OtpType.LOGIN);
        return Map.of("message", "Credentials verified. OTP sent to your email.", "email", user.getEmail());
    }

    // ─── LOGIN Step 2 — Verify OTP ─────────────────────────
    public AuthResponse verifyLogin(VerifyOtpRequest request) {
        OtpCode otp = otpRepository
                .findLatestValid(request.getEmail().toLowerCase().trim(), OtpType.LOGIN)
                .orElseThrow(() -> new RuntimeException("Invalid or expired OTP."));

        if (!otp.getCode().equals(request.getOtp()))
            throw new RuntimeException("Invalid or expired OTP.");

        otp.setUsed(true);
        otpRepository.save(otp);

        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new RuntimeException("User not found."));

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getOrganizationId());

        return new AuthResponse(
                token,
                user.getRole().name(),
                user.getFullName(),
                user.getEmail(),
                user.getStudentId(),
                user.getOrganizationId());
    }

    // ─── GUEST Login ───────────────────────────────────────
    public AuthResponse guestLogin() {
        String token = jwtService.generateToken("guest", Role.GUEST.name());

        return new AuthResponse(
                token,
                Role.GUEST.name(),
                "Guest",
                null,
                null,
                null);
    }

    // ─── RESEND OTP ────────────────────────────────────────
    public String resendOtp(String email, String type) {
        OtpType otpType;
        try {
            otpType = OtpType.valueOf(type.toUpperCase());
        } catch (Exception e) {
            throw new RuntimeException("Invalid OTP type. Must be LOGIN or REGISTER.");
        }

        userRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new RuntimeException("No account found with that email."));

        saveAndSendOTP(email.toLowerCase().trim(), otpType);

        return "OTP resent. Check your email.";
    }

    // ─── CREATE OFFICER ACCOUNT (admin only) ───────────────
    /**
     * Creates an organization's single officer account. The organization decides the role: the
     * Editor-in-Chief for a publication, a PIO for every other organization. The new account is also
     * added to the organization's officer list, so the two never disagree.
     */
    @org.springframework.transaction.annotation.Transactional
    public String createOfficer(CreateOfficerRequest request, User admin) {
        Organization org = organizationRepository.findById(request.getOrganizationId())
                .orElseThrow(() -> new FieldValidationException("organizationId", "Organization not found"));
        Role role = org.officerRole();
        String title = role.officerTitle();
        userRepository.findFirstByOrganization_IdAndRoleIn(org.getId(), List.of(Role.PIO, Role.EDITOR_IN_CHIEF))
                .ifPresent(existing -> {
                    throw new FieldValidationException("organizationId", org.getName() + " already has "
                            + (role == Role.EDITOR_IN_CHIEF ? "an " : "a ") + title + ": " + existing.getFullName());
                });
        if (userRepository.existsByEmail(request.getEmail().toLowerCase().trim()))
            throw new FieldValidationException("email", "This email is already registered");
        if (userRepository.existsByStudentId(request.getStudentId().trim()))
            throw new FieldValidationException("studentId", "This student ID is already registered");

        validatePassword(request.getPassword());

        User officer = new User();
        officer.setFullName(request.getFullName().trim().replaceAll("\\s+", " "));
        officer.setStudentId(request.getStudentId().trim());
        officer.setBirthDate(request.getBirthDate());
        officer.setProgram(request.getProgram());
        officer.setYearLevel(request.getYearLevel());
        officer.setEmail(request.getEmail().toLowerCase().trim());
        officer.setPassword(passwordEncoder.encode(request.getPassword()));
        officer.setRole(role);
        officer.setOrganization(org);
        officer.setIsVerified(true);
        userRepository.save(officer);

        org.addOfficer(officer, title, java.time.LocalDate.now());
        organizationRepository.save(org);
        auditLogger.recordAccountChange(admin, "OFFICER_ACCOUNT_CREATED",
                "Created the " + title + " account of " + org.getName() + " for " + officer.getFullName());
        return title + " account created for " + org.getName() + ".";
    }

    // ─── MY ACCOUNT: profile details ───────────────────────
    /**
     * Updates the signed-in user's own details, for example after shifting programs.
     * Students and officers (PIO, Editor-in-Chief) must keep a program, year level and birth date; the admin only has a name.
     */
    @org.springframework.transaction.annotation.Transactional
    public User updateProfile(User user, UpdateProfileRequest request) {
        boolean student = user.getRole() == Role.STUDENT || user.getRole().isOrganizationOfficer();
        if (student) {
            if (request.getProgram() == null || request.getProgram().isBlank())
                throw new FieldValidationException("program", "Choose your program");
            if (request.getYearLevel() == null)
                throw new FieldValidationException("yearLevel", "Choose your year level");
            if (request.getBirthDate() == null)
                throw new FieldValidationException("birthDate", "Enter your birth date");
        }

        java.util.List<String> changes = new java.util.ArrayList<>();
        String fullName = request.getFullName().trim().replaceAll("\\s+", " ");
        if (!fullName.equals(user.getFullName())) {
            changes.add("name");
            user.setFullName(fullName);
        }
        if (student) {
            String program = request.getProgram().trim();
            if (!program.equals(user.getProgram())) {
                changes.add("program from " + user.getProgram() + " to " + program);
                user.setProgram(program);
            }
            if (!request.getYearLevel().equals(user.getYearLevel())) {
                changes.add("year level from " + user.getYearLevel() + " to " + request.getYearLevel());
                user.setYearLevel(request.getYearLevel());
            }
            if (!request.getBirthDate().equals(user.getBirthDate())) {
                changes.add("birth date");
                user.setBirthDate(request.getBirthDate());
            }
        }
        if (!changes.isEmpty()) {
            userRepository.save(user);
            auditLogger.recordAccountChange(user, "PROFILE_UPDATED", "Changed " + String.join(", ", changes));
        }
        return user;
    }

    // ─── MY ACCOUNT: change password ───────────────────────
    @org.springframework.transaction.annotation.Transactional
    public void changePassword(User user, ChangePasswordRequest request) {
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword()))
            throw new FieldValidationException("currentPassword", "Current password is incorrect");
        try {
            validatePassword(request.getNewPassword());
        } catch (FieldValidationException e) {
            throw new FieldValidationException("newPassword", e.getMessage());
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword()))
            throw new FieldValidationException("newPassword", "Choose a password different from your current one");
        if (!request.getNewPassword().equals(request.getConfirmPassword()))
            throw new FieldValidationException("confirmPassword", "Passwords do not match");
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        auditLogger.recordAccountChange(user, "PASSWORD_CHANGED", "Changed their password");
    }
}