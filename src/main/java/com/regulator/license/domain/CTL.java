package com.regulator.license.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Cellular Telecommunications License (CTL)
 * - Validity: 15 years from issue date
 * - Application fee: USD 800
 * - License fee: USD 100,000,000
 * - Annual contribution to Universal Services Fund: USD 3,000
 * - No annual frequency fee
 */
@Entity
@DiscriminatorValue("CTL")
@NoArgsConstructor
public class CTL extends License {

    private static final int VALIDITY_YEARS = 15;
    private static final BigDecimal DEFAULT_APPLICATION_FEE = new BigDecimal("800.00");
    private static final BigDecimal DEFAULT_LICENSE_FEE = new BigDecimal("100000000.00");
    private static final BigDecimal DEFAULT_ANNUAL_CONTRIBUTION = new BigDecimal("3000.00");

    public CTL(String companyName, LocalDate issueDate, String gpsCoordinates, String email) {
        super(
            null,
            companyName,
            issueDate,
            gpsCoordinates,
            email,
            DEFAULT_APPLICATION_FEE,
            DEFAULT_LICENSE_FEE,
            VALIDITY_YEARS,
            BigDecimal.ZERO, // No frequency fee
            DEFAULT_ANNUAL_CONTRIBUTION
        );
    }

    public CTL(Long id, String companyName, LocalDate issueDate, String gpsCoordinates, String email,
               BigDecimal applicationFee, BigDecimal licenseFee, BigDecimal annualContribution) {
        super(
            id,
            companyName,
            issueDate,
            gpsCoordinates,
            email,
            applicationFee,
            licenseFee,
            VALIDITY_YEARS,
            BigDecimal.ZERO, // No frequency fee
            annualContribution
        );
    }

    @Override
    public int yearsBeforeExpiry() {
        return super.yearsBeforeExpiry();
    }
}
