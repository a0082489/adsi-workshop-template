package com.example.attendance.auth;

import com.example.attendance.auth.dto.LoginRequest;
import com.example.attendance.auth.dto.LoginResponse;
import com.example.attendance.common.exception.UnauthorizedException;
import com.example.attendance.company.Company;
import com.example.attendance.config.JwtTokenProvider;
import com.example.attendance.employee.Employee;
import com.example.attendance.employee.EmployeeRepository;
import com.example.attendance.employee.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    private AuthServiceImpl authService;

    private Employee testEmployee;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(employeeRepository, passwordEncoder, jwtTokenProvider);

        Company company = Company.builder().id(1L).name("テスト株式会社").build();
        testEmployee = Employee.builder()
                .id(1L)
                .email("tanaka@example.com")
                .name("田中太郎")
                .passwordHash("$2a$10$hashedpassword")
                .role(Role.EMPLOYEE)
                .company(company)
                .hireDate(LocalDate.of(2024, 4, 1))
                .active(true)
                .build();
    }

    @Test
    @DisplayName("正しい認証情報でログインするとトークンが返される")
    void login_validCredentials_returnsToken() {
        when(employeeRepository.findByEmail("tanaka@example.com")).thenReturn(Optional.of(testEmployee));
        when(passwordEncoder.matches("password123", "$2a$10$hashedpassword")).thenReturn(true);
        when(jwtTokenProvider.generateToken(eq(1L), eq("tanaka@example.com"), eq("EMPLOYEE"), eq(1L)))
                .thenReturn("jwt-token");

        LoginResponse response = authService.login(new LoginRequest("tanaka@example.com", "password123"));

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.employee().name()).isEqualTo("田中太郎");
        assertThat(response.employee().role()).isEqualTo("EMPLOYEE");
    }

    @Test
    @DisplayName("存在しないメールアドレスでログインすると認証エラー")
    void login_nonExistentEmail_throwsUnauthorized() {
        when(employeeRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("unknown@example.com", "password")))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("メールアドレスまたはパスワードが正しくありません");
    }

    @Test
    @DisplayName("パスワードが不正な場合は認証エラー")
    void login_wrongPassword_throwsUnauthorized() {
        when(employeeRepository.findByEmail("tanaka@example.com")).thenReturn(Optional.of(testEmployee));
        when(passwordEncoder.matches("wrongpassword", "$2a$10$hashedpassword")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("tanaka@example.com", "wrongpassword")))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("メールアドレスまたはパスワードが正しくありません");
    }

    @Test
    @DisplayName("無効化された社員はログインできない")
    void login_inactiveEmployee_throwsUnauthorized() {
        testEmployee.setActive(false);
        when(employeeRepository.findByEmail("tanaka@example.com")).thenReturn(Optional.of(testEmployee));

        assertThatThrownBy(() -> authService.login(new LoginRequest("tanaka@example.com", "password123")))
                .isInstanceOf(UnauthorizedException.class);
    }
}
