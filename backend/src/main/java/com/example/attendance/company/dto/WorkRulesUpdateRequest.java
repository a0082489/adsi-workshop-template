package com.example.attendance.company.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

public record WorkRulesUpdateRequest(
        LocalTime coreTimeStart,
        LocalTime coreTimeEnd,
        BigDecimal standardWorkingHours,
        BigDecimal breakHours,
        String overtimeCalcRule
) {}
