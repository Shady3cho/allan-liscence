package com.regulator.license.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = CTLDTO.class, name = "CTL"),
    @JsonSubTypes.Type(value = PRSLDTO.class, name = "PRSL")
})
public abstract class LicenseDTO {

    private Long id;

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotNull(message = "Issue date is required")
    private LocalDate issueDate;

    @NotBlank(message = "GPS coordinates are required")
    private String gpsCoordinates;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotNull(message = "Application fee is required")
    @PositiveOrZero(message = "Application fee must be non-negative")
    private BigDecimal applicationFee;

    @NotNull(message = "License fee is required")
    @PositiveOrZero(message = "License fee must be non-negative")
    private BigDecimal licenseFee;

    @NotNull(message = "Validity period is required")
    private Integer validityPeriodYears;

    @PositiveOrZero(message = "Annual frequency fee must be non-negative")
    private BigDecimal annualFrequencyFee;

    @PositiveOrZero(message = "Annual contribution must be non-negative")
    private BigDecimal annualContribution;

    private Integer yearsBeforeExpiry;
}
