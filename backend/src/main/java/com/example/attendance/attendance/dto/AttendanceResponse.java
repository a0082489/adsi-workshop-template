package com.example.attendance.attendance.dto;

import com.example.attendance.attendance.Attendance;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AttendanceResponse(
        Long id,
        LocalDate workDate,
        LocalDateTime clockIn,
        LocalDateTime clockOut,
        Integer workingMinutes,
        boolean modified
) {
    public static AttendanceResponse from(Attendance attendance) {
        return new AttendanceResponse(
                attendance.getId(),
                attendance.getWorkDate(),
                attendance.getClockIn(),
                attendance.getClockOut(),
                attendance.getWorkingMinutes(),
                attendance.isModified()
        );
    }
}
