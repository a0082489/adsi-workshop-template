package com.example.attendance.attendance;

import com.example.attendance.common.exception.ConflictException;
import com.example.attendance.company.Company;
import com.example.attendance.employee.Employee;
import com.example.attendance.employee.EmployeeRepository;
import com.example.attendance.employee.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceImplTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    private AttendanceServiceImpl attendanceService;

    private Employee employee;
    private Company company;

    @BeforeEach
    void setUp() {
        attendanceService = new AttendanceServiceImpl(attendanceRepository, employeeRepository);

        company = Company.builder()
                .id(1L)
                .name("テスト株式会社")
                .standardWorkingHours(new BigDecimal("8.0"))
                .breakHours(new BigDecimal("1.0"))
                .build();

        employee = Employee.builder()
                .id(1L)
                .employeeCode("EMP001")
                .name("田中太郎")
                .email("tanaka@example.com")
                .role(Role.EMPLOYEE)
                .company(company)
                .hireDate(LocalDate.of(2024, 4, 1))
                .build();
    }

    @Test
    @DisplayName("clockIn: 未打刻の場合、出勤記録が作成される")
    void clockIn_notYetClockedIn_createsAttendance() {
        LocalDate today = LocalDate.now();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(attendanceRepository.findByEmployeeIdAndWorkDate(1L, today)).thenReturn(Optional.empty());
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> {
            Attendance a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        Attendance result = attendanceService.clockIn(1L);

        assertThat(result.getClockIn()).isNotNull();
        assertThat(result.getWorkDate()).isEqualTo(today);
        assertThat(result.getEmployee().getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("clockIn: 既に出勤済みの場合、ConflictExceptionが投げられる")
    void clockIn_alreadyClockedIn_throwsConflict() {
        LocalDate today = LocalDate.now();
        Attendance existing = Attendance.builder()
                .id(1L)
                .employee(employee)
                .workDate(today)
                .clockIn(LocalDateTime.now().minusHours(2))
                .build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(attendanceRepository.findByEmployeeIdAndWorkDate(1L, today)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> attendanceService.clockIn(1L))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("clockOut: 出勤済みの場合、退勤記録と実労働時間が計算される")
    void clockOut_clockedIn_recordsClockOutAndCalculatesMinutes() {
        LocalDate today = LocalDate.now();
        LocalDateTime clockInTime = LocalDateTime.now().minusHours(3);
        Attendance existing = Attendance.builder()
                .id(1L)
                .employee(employee)
                .workDate(today)
                .clockIn(clockInTime)
                .build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(attendanceRepository.findByEmployeeIdAndWorkDate(1L, today)).thenReturn(Optional.of(existing));
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> inv.getArgument(0));

        Attendance result = attendanceService.clockOut(1L);

        assertThat(result.getClockOut()).isNotNull();
        assertThat(result.getWorkingMinutes()).isNotNull();
        // 3h - 1h break = 2h = 120min
        assertThat(result.getWorkingMinutes()).isEqualTo(120);
    }

    @Test
    @DisplayName("clockOut: 未出勤の場合、IllegalStateExceptionが投げられる")
    void clockOut_notClockedIn_throwsException() {
        LocalDate today = LocalDate.now();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(attendanceRepository.findByEmployeeIdAndWorkDate(1L, today)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> attendanceService.clockOut(1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("modifyAttendance: 時刻を変更すると実労働時間が再計算されmodifiedがtrueになる")
    void modifyAttendance_validTimes_recalculatesAndSetsModified() {
        LocalDate date = LocalDate.of(2026, 7, 14);
        LocalDateTime originalClockIn = date.atTime(9, 0);
        Attendance existing = Attendance.builder()
                .id(1L)
                .employee(employee)
                .workDate(date)
                .clockIn(originalClockIn)
                .clockOut(date.atTime(18, 0))
                .workingMinutes(480)
                .modified(false)
                .build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(attendanceRepository.findByEmployeeIdAndWorkDate(1L, date)).thenReturn(Optional.of(existing));
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> inv.getArgument(0));

        LocalDateTime newClockIn = date.atTime(8, 0);
        LocalDateTime newClockOut = date.atTime(19, 0);
        Attendance result = attendanceService.modifyAttendance(1L, date, newClockIn, newClockOut);

        assertThat(result.getClockIn()).isEqualTo(newClockIn);
        assertThat(result.getClockOut()).isEqualTo(newClockOut);
        assertThat(result.isModified()).isTrue();
        // 19:00 - 8:00 = 11h - 1h break = 10h = 600 min
        assertThat(result.getWorkingMinutes()).isEqualTo(600);
    }

    @Test
    @DisplayName("getMonthlyAttendance: 指定月の勤怠一覧が返される")
    void getMonthlyAttendance_validMonth_returnsList() {
        LocalDate start = LocalDate.of(2026, 7, 1);
        LocalDate end = LocalDate.of(2026, 7, 31);
        List<Attendance> attendances = List.of(
                Attendance.builder().id(1L).employee(employee).workDate(start).clockIn(start.atTime(9, 0)).build(),
                Attendance.builder().id(2L).employee(employee).workDate(start.plusDays(1)).clockIn(start.plusDays(1).atTime(9, 0)).build()
        );

        when(attendanceRepository.findByEmployeeIdAndDateRange(1L, start, end)).thenReturn(attendances);

        List<Attendance> result = attendanceService.getMonthlyAttendance(1L, 2026, 7);

        assertThat(result).hasSize(2);
    }
}
