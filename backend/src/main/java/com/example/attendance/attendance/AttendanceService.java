package com.example.attendance.attendance;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface AttendanceService {

    Attendance clockIn(Long employeeId);

    Attendance clockOut(Long employeeId);

    Attendance modifyAttendance(Long employeeId, LocalDate date, LocalDateTime clockIn, LocalDateTime clockOut);

    Attendance getByDate(Long employeeId, LocalDate date);

    List<Attendance> getMonthlyAttendance(Long employeeId, int year, int month);
}
