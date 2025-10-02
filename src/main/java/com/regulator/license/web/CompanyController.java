package com.regulator.license.web;

import com.regulator.license.dto.CompanyLocationDTO;
import com.regulator.license.service.LicenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
@Tag(name = "Company Locations", description = "Company geolocation data for mapping")
@SecurityRequirement(name = "bearer-jwt")
public class CompanyController {

    private final LicenseService licenseService;

    @GetMapping("/locations")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    @Operation(summary = "Get all company locations with GPS coordinates")
    public ResponseEntity<List<CompanyLocationDTO>> getCompanyLocations() {
        List<CompanyLocationDTO> locations = licenseService.getCompanyLocations();
        return ResponseEntity.ok(locations);
    }
}
