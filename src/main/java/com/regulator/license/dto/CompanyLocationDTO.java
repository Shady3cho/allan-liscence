package com.regulator.license.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyLocationDTO {

    private String companyName;
    private Double latitude;
    private Double longitude;
    private Long licenseId;
    private String licenseType;
}
