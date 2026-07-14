package com.example.attendance.company.dto;

import com.example.attendance.company.Company;

import java.math.BigDecimal;
import java.time.LocalTime;

public record CompanyResponse(
        Long id,
        String name,
        LocalTime coreTimeStart,
        LocalTime coreTimeEnd,
        BigDecimal standardWorkingHours,
        BigDecimal breakHours
) {
    public static CompanyResponse from(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getCoreTimeStart(),
                company.getCoreTimeEnd(),
                company.getStandardWorkingHours(),
                company.getBreakHours()
        );
    }
}
