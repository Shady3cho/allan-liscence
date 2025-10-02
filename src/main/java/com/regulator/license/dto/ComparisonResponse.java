package com.regulator.license.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComparisonResponse {

    private boolean equal;
    private Map<String, Object[]> differences;
}
