package com.regulator.license.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComparisonRequest {

    @NotNull(message = "First license ID is required")
    private Long idA;

    @NotNull(message = "Second license ID is required")
    private Long idB;
}
