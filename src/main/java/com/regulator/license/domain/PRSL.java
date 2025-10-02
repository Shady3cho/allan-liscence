package com.regulator.license.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Public Radio Station License (PRSL)
 * - Validity: stated in the license (variable)
 * - Application fee: USD 350
 * - License fee: USD 2,000,000
 * - Annual frequency fee: USD 2,000
 * - No contribution to Universal Services Fund
 */
@Entity
@DiscriminatorValue("PRSL")
@NoArgsConstructor
public class PRSL extends License {

    private static final BigDecimal DEFAULT_APPLICATION_FEE = new BigDecimal("350.00");
    private static final BigDecimal DEFAULT_LICENSE_FEE = new BigDecimal("2000000.00");
    private static final BigDecimal DEFAULT_ANNUAL_FREQUENCY_FEE = new BigDecimal("2000.00");

    public PRSL(String companyName, LocalDate issueDate, String gpsCoordinates, String email,
                Integer validityPeriodYears) {
        super(
            null,
            companyName,
            issueDate,
            gpsCoordinates,
            email,
            DEFAULT_APPLICATION_FEE,
            DEFAULT_LICENSE_FEE,
            validityPeriodYears,
            DEFAULT_ANNUAL_FREQUENCY_FEE,
            BigDecimal.ZERO // No USF contribution
        );
    }

    public PRSL(Long id, String companyName, LocalDate issueDate, String gpsCoordinates, String email,
                BigDecimal applicationFee, BigDecimal licenseFee, Integer validityPeriodYears,
                BigDecimal annualFrequencyFee) {
        super(
            id,
            companyName,
            issueDate,
            gpsCoordinates,
            email,
            applicationFee,
            licenseFee,
            validityPeriodYears,
            annualFrequencyFee,
            BigDecimal.ZERO // No USF contribution
        );
    }

    @Override
    public int yearsBeforeExpiry() {
        return super.yearsBeforeExpiry();
    }
}
