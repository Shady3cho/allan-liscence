package com.regulator.license.repository;

import com.regulator.license.domain.License;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LicenseRepository extends JpaRepository<License, Long> {

    List<License> findByCompanyNameContainingIgnoreCase(String companyName);

    @Query("SELECT l FROM License l WHERE TYPE(l) = :licenseType")
    List<License> findByLicenseType(@Param("licenseType") Class<? extends License> licenseType);
}
