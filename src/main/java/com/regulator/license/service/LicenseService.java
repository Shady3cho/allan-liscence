package com.regulator.license.service;

import com.regulator.license.domain.CTL;
import com.regulator.license.domain.License;
import com.regulator.license.domain.PRSL;
import com.regulator.license.dto.*;
import com.regulator.license.mapper.LicenseMapper;
import com.regulator.license.repository.LicenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class LicenseService {

    private final LicenseRepository licenseRepository;
    private final LicenseMapper licenseMapper;

    public LicenseDTO createLicense(LicenseDTO dto) {
        License license;

        if (dto instanceof CTLDTO) {
            license = licenseMapper.toEntity((CTLDTO) dto);
        } else if (dto instanceof PRSLDTO) {
            license = licenseMapper.toEntity((PRSLDTO) dto);
        } else {
            throw new IllegalArgumentException("Unknown license type");
        }

        license = licenseRepository.save(license);
        return licenseMapper.toDTOPolymorphic(license);
    }

    public LicenseDTO updateLicense(Long id, LicenseDTO dto) {
        License existing = getLicenseById(id);

        if (!existing.getClass().getSimpleName().equals(dto.getClass().getSimpleName().replace("DTO", ""))) {
            throw new IllegalArgumentException("Cannot change license type");
        }

        existing.setCompanyName(dto.getCompanyName());
        existing.setIssueDate(dto.getIssueDate());
        existing.setGpsCoordinates(dto.getGpsCoordinates());
        existing.setEmail(dto.getEmail());
        existing.setApplicationFee(dto.getApplicationFee());
        existing.setLicenseFee(dto.getLicenseFee());
        existing.setValidityPeriodYears(dto.getValidityPeriodYears());
        existing.setAnnualFrequencyFee(dto.getAnnualFrequencyFee());
        existing.setAnnualContribution(dto.getAnnualContribution());

        existing = licenseRepository.save(existing);
        return licenseMapper.toDTOPolymorphic(existing);
    }

    public void deleteLicense(Long id) {
        licenseRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public LicenseDTO getLicense(Long id) {
        License license = getLicenseById(id);
        return licenseMapper.toDTOPolymorphic(license);
    }

    @Transactional(readOnly = true)
    public List<LicenseDTO> getAllLicenses(String type, String companyName, Boolean expiringSoon) {
        List<License> licenses;

        if (type != null) {
            Class<? extends License> licenseClass = type.equalsIgnoreCase("CTL") ? CTL.class : PRSL.class;
            licenses = licenseRepository.findByLicenseType(licenseClass);
        } else if (companyName != null) {
            licenses = licenseRepository.findByCompanyNameContainingIgnoreCase(companyName);
        } else {
            licenses = licenseRepository.findAll();
        }

        // Filter expiring soon in memory if requested
        if (Boolean.TRUE.equals(expiringSoon)) {
            licenses = licenses.stream()
                    .filter(license -> license.yearsBeforeExpiry() <= 1)
                    .collect(Collectors.toList());
        }

        return licenses.stream()
                .map(licenseMapper::toDTOPolymorphic)
                .collect(Collectors.toList());
    }

    public LicenseDTO adjustApplicationFee(Long id, double percentage) {
        License license = getLicenseById(id);
        license.adjustApplicationFee(percentage);
        license = licenseRepository.save(license);
        return licenseMapper.toDTOPolymorphic(license);
    }

    @Transactional(readOnly = true)
    public int getYearsBeforeExpiry(Long id) {
        License license = getLicenseById(id);
        return license.yearsBeforeExpiry();
    }

    @Transactional(readOnly = true)
    public ComparisonResponse compareLicenses(Long idA, Long idB) {
        License licenseA = getLicenseById(idA);
        License licenseB = getLicenseById(idB);

        boolean equal = licenseA.equals(licenseB);
        Map<String, Object[]> differences = new HashMap<>();

        if (!equal) {
            if (!Objects.equals(licenseA.getCompanyName(), licenseB.getCompanyName())) {
                differences.put("companyName", new Object[]{licenseA.getCompanyName(), licenseB.getCompanyName()});
            }
            if (!Objects.equals(licenseA.getIssueDate(), licenseB.getIssueDate())) {
                differences.put("issueDate", new Object[]{licenseA.getIssueDate(), licenseB.getIssueDate()});
            }
            if (!Objects.equals(licenseA.getGpsCoordinates(), licenseB.getGpsCoordinates())) {
                differences.put("gpsCoordinates", new Object[]{licenseA.getGpsCoordinates(), licenseB.getGpsCoordinates()});
            }
            if (!Objects.equals(licenseA.getEmail(), licenseB.getEmail())) {
                differences.put("email", new Object[]{licenseA.getEmail(), licenseB.getEmail()});
            }
            if (!Objects.equals(licenseA.getApplicationFee(), licenseB.getApplicationFee())) {
                differences.put("applicationFee", new Object[]{licenseA.getApplicationFee(), licenseB.getApplicationFee()});
            }
            if (!Objects.equals(licenseA.getLicenseFee(), licenseB.getLicenseFee())) {
                differences.put("licenseFee", new Object[]{licenseA.getLicenseFee(), licenseB.getLicenseFee()});
            }
            if (!Objects.equals(licenseA.getValidityPeriodYears(), licenseB.getValidityPeriodYears())) {
                differences.put("validityPeriodYears", new Object[]{licenseA.getValidityPeriodYears(), licenseB.getValidityPeriodYears()});
            }
            if (!Objects.equals(licenseA.getAnnualFrequencyFee(), licenseB.getAnnualFrequencyFee())) {
                differences.put("annualFrequencyFee", new Object[]{licenseA.getAnnualFrequencyFee(), licenseB.getAnnualFrequencyFee()});
            }
            if (!Objects.equals(licenseA.getAnnualContribution(), licenseB.getAnnualContribution())) {
                differences.put("annualContribution", new Object[]{licenseA.getAnnualContribution(), licenseB.getAnnualContribution()});
            }
            if (!licenseA.getClass().equals(licenseB.getClass())) {
                differences.put("type", new Object[]{licenseA.getClass().getSimpleName(), licenseB.getClass().getSimpleName()});
            }
        }

        return new ComparisonResponse(equal, differences);
    }

    @Transactional(readOnly = true)
    public List<CompanyLocationDTO> getCompanyLocations() {
        return licenseRepository.findAll().stream()
                .map(license -> {
                    String[] coords = license.getGpsCoordinates().split(",");
                    double lat = coords.length > 0 ? Double.parseDouble(coords[0].trim()) : 0.0;
                    double lon = coords.length > 1 ? Double.parseDouble(coords[1].trim()) : 0.0;

                    return new CompanyLocationDTO(
                            license.getCompanyName(),
                            lat,
                            lon,
                            license.getId(),
                            license.getClass().getSimpleName()
                    );
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<License> getLicensesExpiringBetween(LocalDate start, LocalDate end) {
        return licenseRepository.findAll().stream()
                .filter(license -> {
                    LocalDate expiryDate = license.getIssueDate().plusYears(license.getValidityPeriodYears());
                    return !expiryDate.isBefore(start) && !expiryDate.isAfter(end);
                })
                .collect(Collectors.toList());
    }

    private License getLicenseById(Long id) {
        return licenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("License not found with id: " + id));
    }
}
