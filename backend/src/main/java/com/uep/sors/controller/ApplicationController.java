package com.uep.sors.controller;

import com.uep.sors.dto.ApiResponse;
import com.uep.sors.dto.ApplicationReviewDTO;
import com.uep.sors.dto.ApplicationSubmissionDTO;
import com.uep.sors.entity.Application;
import com.uep.sors.security.CurrentUser;
import com.uep.sors.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final CurrentUser currentUser;

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping
    public ResponseEntity<ApiResponse<Application>> submitApplication(@Valid @RequestBody ApplicationSubmissionDTO dto) {
        Application application = applicationService.submitApplication(dto, currentUser.get());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Application submitted successfully", application));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/me")
    public ApiResponse<List<Application>> myApplications() {
        return new ApiResponse<>(true, "Applications retrieved successfully",
                applicationService.getMyApplications(currentUser.get()));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PIO', 'EDITOR_IN_CHIEF', 'STUDENT')")
    @GetMapping("/{id}")
    public ApiResponse<Application> getApplicationById(@PathVariable Long id) {
        return new ApiResponse<>(true, "Application retrieved successfully",
                applicationService.getApplicationById(id, currentUser.get()));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PIO', 'EDITOR_IN_CHIEF')")
    @GetMapping("/organization/{organizationId}")
    public ApiResponse<List<Application>> getApplicationsByOrganization(@PathVariable Long organizationId) {
        return new ApiResponse<>(true, "Applications retrieved successfully",
                applicationService.getApplicationsByOrganization(organizationId, currentUser.get()));
    }

    /** Kept for the existing application history page; students may only read their own. */
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    @GetMapping("/student/{studentNumber}")
    public ApiResponse<List<Application>> getApplicationsByStudent(@PathVariable String studentNumber) {
        return new ApiResponse<>(true, "Applications retrieved successfully",
                applicationService.getApplicationsByStudentNumber(studentNumber, currentUser.get()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ApiResponse<Object> deleteApplication(@PathVariable Long id) {
        applicationService.deleteApplication(id);
        return new ApiResponse<>(true, "Application deleted successfully");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PIO', 'EDITOR_IN_CHIEF')")
    @PutMapping("/{id}/approve")
    public ApiResponse<Application> approveApplication(@PathVariable Long id,
                                                       @RequestBody(required = false) ApplicationReviewDTO review) {
        return new ApiResponse<>(true, "Application approved successfully",
                applicationService.approveApplication(id, review == null ? null : review.getReviewNotes(), currentUser.get()));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'PIO', 'EDITOR_IN_CHIEF')")
    @PutMapping("/{id}/reject")
    public ApiResponse<Application> rejectApplication(@PathVariable Long id,
                                                      @RequestBody(required = false) ApplicationReviewDTO review) {
        return new ApiResponse<>(true, "Application rejected successfully",
                applicationService.rejectApplication(id, review == null ? null : review.getReviewNotes(), currentUser.get()));
    }
}
