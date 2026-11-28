package com.uep.sors.controller;

import com.uep.sors.dto.ApiResponse;
import com.uep.sors.dto.ApplicationReviewDTO;
import com.uep.sors.dto.ApplicationSubmissionDTO;
import com.uep.sors.entity.Application;
import com.uep.sors.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "${cors.allowed-origins}")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping
    public ResponseEntity<ApiResponse<Application>> submitApplication(
            @Valid @RequestBody ApplicationSubmissionDTO dto) {
        log.info("Received application submission for organization: {}", dto.getOrganizationId());
        Application application = applicationService.submitApplication(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Application submitted successfully", application));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PIO')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Application>> getApplicationById(@PathVariable Long id) {
        Application application = applicationService.getApplicationById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Application retrieved successfully", application));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PIO')")
    @GetMapping("/organization/{organizationId}")
    public ResponseEntity<ApiResponse<List<Application>>> getApplicationsByOrganization(
            @PathVariable Long organizationId) {
        log.info("Fetching applications for organization: {}", organizationId);
        List<Application> applications = applicationService.getApplicationsByOrganization(organizationId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Applications retrieved successfully", applications));
    }

    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    @GetMapping("/student/{studentNumber}")
    public ResponseEntity<ApiResponse<List<Application>>> getApplicationsByStudent(
            @PathVariable String studentNumber) {
        log.info("Fetching applications for student: {}", studentNumber);
        List<Application> applications = applicationService.getApplicationsByStudent(studentNumber);
        return ResponseEntity.ok(new ApiResponse<>(true, "Applications retrieved successfully", applications));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteApplication(@PathVariable Long id) {
        applicationService.deleteApplication(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Application deleted successfully"));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PIO')")
    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<Application>> approveApplication(
            @PathVariable Long id,
            @RequestBody ApplicationReviewDTO reviewDTO) {
        log.info("Approving application: {}", id);
        Application application = applicationService.approveApplication(id, reviewDTO.getReviewNotes());
        return ResponseEntity.ok(new ApiResponse<>(true, "Application approved successfully", application));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PIO')")
    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<Application>> rejectApplication(
            @PathVariable Long id,
            @RequestBody ApplicationReviewDTO reviewDTO) {
        log.info("Rejecting application: {}", id);
        Application application = applicationService.rejectApplication(id, reviewDTO.getReviewNotes());
        return ResponseEntity.ok(new ApiResponse<>(true, "Application rejected successfully", application));
    }
}