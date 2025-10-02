package com.regulator.license.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Entity
@Table(name = "licenses")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "license_type", discriminatorType = DiscriminatorType.STRING)
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class License {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Company name is required")
    @Column(nullable = false)
    private String companyName;

    @NotNull(message = "Issue date is required")
    @Column(nullable = false)
    private LocalDate issueDate;

    @NotBlank(message = "GPS coordinates are required")
    @Column(nullable = false)
    private String gpsCoordinates;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Column(nullable = false)
    private String email;

    @NotNull(message = "Application fee is required")
    @PositiveOrZero(message = "Application fee must be non-negative")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal applicationFee;

    @NotNull(message = "License fee is required")
    @PositiveOrZero(message = "License fee must be non-negative")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal licenseFee;

    @NotNull(message = "Validity period is required")
    @Column(nullable = false)
    private Integer validityPeriodYears;

    @PositiveOrZero(message = "Annual frequency fee must be non-negative")
    @Column(precision = 15, scale = 2)
    private BigDecimal annualFrequencyFee;

    @PositiveOrZero(message = "Annual contribution must be non-negative")
    @Column(precision = 15, scale = 2)
    private BigDecimal annualContribution;

    /**
     * Computes the number of years before the license expires.
     * Returns 0 if the license has already expired.
     */
    public int yearsBeforeExpiry() {
        LocalDate expiryDate = issueDate.plusYears(validityPeriodYears);
        long yearsBetween = ChronoUnit.YEARS.between(LocalDate.now(), expiryDate);
        return Math.max(0, (int) yearsBetween);
    }

    /**
     * Adjusts the application fee by the given percentage.
     * @param percentage The percentage to adjust by (positive or negative)
     */
    public void adjustApplicationFee(double percentage) {
        BigDecimal multiplier = BigDecimal.ONE.add(
            BigDecimal.valueOf(percentage).divide(BigDecimal.valueOf(100))
        );
        this.applicationFee = this.applicationFee.multiply(multiplier);
    }

    /**
     * Compares this license with another for equality based on all attributes.
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;

        License license = (License) other;

        return Objects.equals(id, license.id) &&
               Objects.equals(companyName, license.companyName) &&
               Objects.equals(issueDate, license.issueDate) &&
               Objects.equals(gpsCoordinates, license.gpsCoordinates) &&
               Objects.equals(email, license.email) &&
               Objects.equals(applicationFee, license.applicationFee) &&
               Objects.equals(licenseFee, license.licenseFee) &&
               Objects.equals(validityPeriodYears, license.validityPeriodYears) &&
               Objects.equals(annualFrequencyFee, license.annualFrequencyFee) &&
               Objects.equals(annualContribution, license.annualContribution);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, companyName, issueDate, gpsCoordinates, email,
                          applicationFee, licenseFee, validityPeriodYears,
                          annualFrequencyFee, annualContribution);
    }
}
