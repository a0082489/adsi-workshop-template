package com.example.attendance.attendance;

import com.example.attendance.attendance.dto.AttendanceModifyRequest;
import com.example.attendance.attendance.dto.AttendanceResponse;
import com.example.attendance.config.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/clock-in")
    public ResponseEntity<AttendanceResponse> clockIn() {
        Long employeeId = SecurityUtil.getCurrentEmployeeId();
        Attendance attendance = attendanceService.clockIn(employeeId);
        return ResponseEntity.ok(AttendanceResponse.from(attendance));
    }

    @PostMapping("/clock-out")
    public ResponseEntity<AttendanceResponse> clockOut() {
        Long employeeId = SecurityUtil.getCurrentEmployeeId();
        Attendance attendance = attendanceService.clockOut(employeeId);
        return ResponseEntity.ok(AttendanceResponse.from(attendance));
    }

    @GetMapping("/{date}")
    public ResponseEntity<AttendanceResponse> getByDate(@PathVariable LocalDate date) {
        Long employeeId = SecurityUtil.getCurrentEmployeeId();
        Attendance attendance = attendanceService.getByDate(employeeId, date);
        return ResponseEntity.ok(AttendanceResponse.from(attendance));
    }

    @PutMapping("/{date}")
    public ResponseEntity<AttendanceResponse> modify(
            @PathVariable LocalDate date,
            @Valid @RequestBody AttendanceModifyRequest request) {
        Long employeeId = SecurityUtil.getCurrentEmployeeId();
        Attendance attendance = attendanceService.modifyAttendance(
                employeeId, date, request.clockIn(), request.clockOut());
        return ResponseEntity.ok(AttendanceResponse.from(attendance));
    }

    @GetMapping
    public ResponseEntity<List<AttendanceResponse>> getMonthly(
            @RequestParam String yearMonth) {
        Long employeeId = SecurityUtil.getCurrentEmployeeId();
        YearMonth ym = YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyy-MM"));
        List<AttendanceResponse> responses = attendanceService
                .getMonthlyAttendance(employeeId, ym.getYear(), ym.getMonthValue())
                .stream()
                .map(AttendanceResponse::from)
                .toList();
        return ResponseEntity.ok(responses);
    }
}
