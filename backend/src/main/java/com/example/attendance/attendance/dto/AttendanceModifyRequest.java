package com.example.attendance.attendance.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AttendanceModifyRequest(
        @NotNull LocalDateTime clockIn,
        LocalDateTime clockOut
) {}
