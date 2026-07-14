package com.example.attendance.attendance;

import com.example.attendance.common.exception.ConflictException;
import com.example.attendance.common.exception.ResourceNotFoundException;
import com.example.attendance.employee.Employee;
import com.example.attendance.employee.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    public AttendanceServiceImpl(AttendanceRepository attendanceRepository,
                                 EmployeeRepository employeeRepository) {
        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public Attendance clockIn(Long employeeId) {
        Employee employee = findEmployee(employeeId);
        LocalDate today = LocalDate.now();

        attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, today)
                .ifPresent(a -> {
                    throw new ConflictException("本日は既に出勤打刻済みです");
                });

        Attendance attendance = Attendance.builder()
                .employee(employee)
                .workDate(today)
                .clockIn(LocalDateTime.now())
                .build();

        return attendanceRepository.save(attendance);
    }

    @Override
    public Attendance clockOut(Long employeeId) {
        Employee employee = findEmployee(employeeId);
        LocalDate today = LocalDate.now();

        Attendance attendance = attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, today)
                .orElseThrow(() -> new IllegalStateException("出勤打刻がありません"));

        if (attendance.getClockIn() == null) {
            throw new IllegalStateException("出勤打刻がありません");
        }

        LocalDateTime clockOut = LocalDateTime.now();
        attendance.setClockOut(clockOut);
        attendance.setWorkingMinutes(calculateWorkingMinutes(attendance.getClockIn(), clockOut, employee));

        return attendanceRepository.save(attendance);
    }

    @Override
    public Attendance modifyAttendance(Long employeeId, LocalDate date,
                                       LocalDateTime clockIn, LocalDateTime clockOut) {
        Employee employee = findEmployee(employeeId);

        Attendance attendance = attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, date)
                .orElseThrow(() -> new ResourceNotFoundException("指定日の勤怠記録が見つかりません"));

        attendance.setClockIn(clockIn);
        attendance.setClockOut(clockOut);
        attendance.setModified(true);

        if (clockOut != null) {
            attendance.setWorkingMinutes(calculateWorkingMinutes(clockIn, clockOut, employee));
        } else {
            attendance.setWorkingMinutes(null);
        }

        return attendanceRepository.save(attendance);
    }

    @Override
    @Transactional(readOnly = true)
    public Attendance getByDate(Long employeeId, LocalDate date) {
        return attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, date)
                .orElseThrow(() -> new ResourceNotFoundException("指定日の勤怠記録が見つかりません"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getMonthlyAttendance(Long employeeId, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();
        return attendanceRepository.findByEmployeeIdAndDateRange(employeeId, start, end);
    }

    private Employee findEmployee(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("社員が見つかりません"));
    }

    private int calculateWorkingMinutes(LocalDateTime clockIn, LocalDateTime clockOut, Employee employee) {
        long totalMinutes = Duration.between(clockIn, clockOut).toMinutes();
        BigDecimal breakHours = employee.getCompany().getBreakHours();
        long breakMinutes = breakHours.multiply(new BigDecimal("60")).longValue();
        long workingMinutes = totalMinutes - breakMinutes;
        return (int) Math.max(workingMinutes, 0);
    }
}
