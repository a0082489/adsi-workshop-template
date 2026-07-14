package com.example.attendance.employee;

import com.example.attendance.company.Company;
import com.example.attendance.company.CompanyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private CompanyRepository companyRepository;

    private Company company;

    @BeforeEach
    void setUp() {
        company = companyRepository.save(Company.builder().name("テスト株式会社").build());
    }

    @Test
    @DisplayName("メールアドレスで社員を検索できる")
    void findByEmail_existingEmail_returnsEmployee() {
        Employee employee = Employee.builder()
                .employeeCode("EMP001")
                .company(company)
                .name("田中太郎")
                .email("tanaka@example.com")
                .passwordHash("$2a$10$hash")
                .role(Role.EMPLOYEE)
                .hireDate(LocalDate.of(2024, 4, 1))
                .build();
        employeeRepository.save(employee);

        assertThat(employeeRepository.findByEmail("tanaka@example.com"))
                .isPresent()
                .hasValueSatisfying(e -> assertThat(e.getName()).isEqualTo("田中太郎"));
    }

    @Test
    @DisplayName("存在しないメールアドレスでは空が返る")
    void findByEmail_nonExistent_returnsEmpty() {
        assertThat(employeeRepository.findByEmail("unknown@example.com")).isEmpty();
    }
}
