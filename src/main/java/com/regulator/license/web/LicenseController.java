package com.regulator.license.web;

import com.regulator.license.dto.*;
import com.regulator.license.service.LicenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/licenses")
@RequiredArgsConstructor
@Tag(name = "License Management", description = "License CRUD and operations")
@SecurityRequirement(name = "bearer-jwt")
public class LicenseController {

    private final LicenseService licenseService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @Operation(summary = "Create a new license")
    public ResponseEntity<LicenseDTO> createLicense(@Valid @RequestBody LicenseDTO dto) {
        LicenseDTO created = licenseService.createLicense(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    @Operation(summary = "Get all licenses with optional filters")
    public ResponseEntity<List<LicenseDTO>> getAllLicenses(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) Boolean expiringSoon) {
        List<LicenseDTO> licenses = licenseService.getAllLicenses(type, companyName, expiringSoon);
        return ResponseEntity.ok(licenses);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    @Operation(summary = "Get license by ID")
    public ResponseEntity<LicenseDTO> getLicense(@PathVariable Long id) {
        LicenseDTO license = licenseService.getLicense(id);
        return ResponseEntity.ok(license);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @Operation(summary = "Update a license")
    public ResponseEntity<LicenseDTO> updateLicense(
            @PathVariable Long id,
            @Valid @RequestBody LicenseDTO dto) {
        LicenseDTO updated = licenseService.updateLicense(id, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a license")
    public ResponseEntity<Void> deleteLicense(@PathVariable Long id) {
        licenseService.deleteLicense(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/adjust-application-fee")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @Operation(summary = "Adjust application fee by percentage")
    public ResponseEntity<LicenseDTO> adjustApplicationFee(
            @PathVariable Long id,
            @Valid @RequestBody AdjustFeeRequest request) {
        LicenseDTO updated = licenseService.adjustApplicationFee(id, request.getPercentage());
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}/years-before-expiry")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    @Operation(summary = "Get years before license expiry")
    public ResponseEntity<Map<String, Integer>> getYearsBeforeExpiry(@PathVariable Long id) {
        int years = licenseService.getYearsBeforeExpiry(id);
        return ResponseEntity.ok(Map.of("years", years));
    }

    @PostMapping("/compare")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    @Operation(summary = "Compare two licenses")
    public ResponseEntity<ComparisonResponse> compareLicenses(@Valid @RequestBody ComparisonRequest request) {
        ComparisonResponse comparison = licenseService.compareLicenses(request.getIdA(), request.getIdB());
        return ResponseEntity.ok(comparison);
    }
}
