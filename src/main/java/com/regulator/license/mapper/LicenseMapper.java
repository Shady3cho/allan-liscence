package com.regulator.license.mapper;

import com.regulator.license.domain.CTL;
import com.regulator.license.domain.License;
import com.regulator.license.domain.PRSL;
import com.regulator.license.dto.CTLDTO;
import com.regulator.license.dto.LicenseDTO;
import com.regulator.license.dto.PRSLDTO;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface LicenseMapper {

    CTLDTO toDTO(CTL ctl);

    PRSLDTO toDTO(PRSL prsl);

    CTL toEntity(CTLDTO dto);

    PRSL toEntity(PRSLDTO dto);

    default LicenseDTO toDTOPolymorphic(License license) {
        LicenseDTO dto;
        if (license instanceof CTL) {
            dto = toDTO((CTL) license);
        } else if (license instanceof PRSL) {
            dto = toDTO((PRSL) license);
        } else {
            throw new IllegalArgumentException("Unknown license type");
        }
        dto.setYearsBeforeExpiry(license.yearsBeforeExpiry());
        return dto;
    }
}
