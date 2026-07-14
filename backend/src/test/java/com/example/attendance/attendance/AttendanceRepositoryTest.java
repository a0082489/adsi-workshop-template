package com.example.attendance.attendance;

import com.example.attendance.company.Company;
import com.example.attendance.company.CompanyRepository;
import com.example.attendance.employee.Employee;
import com.example.attendance.employee.EmployeeRepository;
import com.example.attendance.employee.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
class AttendanceRepositoryTest {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private CompanyRepository companyRepository;

    private Employee employee;

    @BeforeEach
    void setUp() {
        Company company = companyRepository.save(Company.builder().name("テスト株式会社").build());
        employee = employeeRepository.save(Employee.builder()
                .employeeCode("EMP001")
                .company(company)
                .name("田中太郎")
                .email("tanaka@example.com")
                .passwordHash("$2a$10$hash")
                .role(Role.EMPLOYEE)
                .hireDate(LocalDate.of(2024, 4, 1))
                .build());
    }

    @Test
    @DisplayName("社員IDと日付で勤怠を取得できる")
    void findByEmployeeIdAndWorkDate_exists_returnsAttendance() {
        LocalDate today = LocalDate.of(2026, 7, 14);
        attendanceRepository.save(Attendance.builder()
                .employee(employee)
                .workDate(today)
                .clockIn(LocalDateTime.of(2026, 7, 14, 9, 0))
                .build());

        assertThat(attendanceRepository.findByEmployeeIdAndWorkDate(employee.getId(), today))
                .isPresent()
                .hasValueSatisfying(a -> assertThat(a.getClockIn()).isNotNull());
    }

    @Test
    @DisplayName("同一社員・同一日の重複登録はエラーになる")
    void save_duplicateEmployeeAndDate_throwsException() {
        LocalDate today = LocalDate.of(2026, 7, 14);
        attendanceRepository.save(Attendance.builder()
                .employee(employee)
                .workDate(today)
                .clockIn(LocalDateTime.of(2026, 7, 14, 9, 0))
                .build());
        attendanceRepository.flush();

        Attendance duplicate = Attendance.builder()
                .employee(employee)
                .workDate(today)
                .clockIn(LocalDateTime.of(2026, 7, 14, 10, 0))
                .build();

        assertThatThrownBy(() -> {
            attendanceRepository.save(duplicate);
            attendanceRepository.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }
}
