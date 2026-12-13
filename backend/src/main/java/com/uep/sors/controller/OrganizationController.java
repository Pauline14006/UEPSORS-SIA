package com.uep.sors.controller;

import com.uep.sors.dto.OrganizationDTO;
import com.uep.sors.dto.OrganizationRequest;
import com.uep.sors.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizations")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;

    /** Public, cached in Redis. */
    @GetMapping
    public List<OrganizationDTO> getAll(@RequestParam(required = false) String category,
                                        @RequestParam(required = false) String search) {
        if (category != null && !category.isBlank()) return organizationService.getByCategory(category);
        if (search != null && !search.isBlank()) return organizationService.searchByName(search);
        return organizationService.getAllOrganizations();
    }

    @GetMapping("/{id}")
    public OrganizationDTO getById(@PathVariable Long id) {
        return organizationService.getOrganizationById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrganizationDTO> create(@Valid @RequestBody OrganizationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(organizationService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public OrganizationDTO update(@PathVariable Long id, @Valid @RequestBody OrganizationRequest request) {
        return organizationService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        organizationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
