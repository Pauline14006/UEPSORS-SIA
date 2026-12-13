package com.uep.sors.controller;

import com.uep.sors.dto.RegistrationPeriodRequest;
import com.uep.sors.entity.RegistrationPeriod;
import com.uep.sors.service.RegistrationPeriodService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registration-periods")
@RequiredArgsConstructor
public class RegistrationPeriodController {

    private final RegistrationPeriodService service;

    @GetMapping
    public List<RegistrationPeriod> getAll() {
        return service.getAll();
    }

    @GetMapping("/organization/{organizationId}")
    public List<RegistrationPeriod> getByOrganization(@PathVariable Long organizationId) {
        return service.getByOrganization(organizationId);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RegistrationPeriod> create(@Valid @RequestBody RegistrationPeriodRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RegistrationPeriod update(@PathVariable Long id, @Valid @RequestBody RegistrationPeriodRequest request) {
        return service.update(id, request);
    }
}
