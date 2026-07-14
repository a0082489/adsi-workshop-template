package com.example.attendance.auth;

import com.example.attendance.auth.dto.LoginRequest;
import com.example.attendance.auth.dto.LoginResponse;
import com.example.attendance.common.exception.UnauthorizedException;
import com.example.attendance.config.JwtTokenProvider;
import com.example.attendance.employee.Employee;
import com.example.attendance.employee.EmployeeRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(EmployeeRepository employeeRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenProvider jwtTokenProvider) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Employee employee = employeeRepository.findByEmail(request.email())
                .filter(Employee::isActive)
                .orElseThrow(() -> new UnauthorizedException("メールアドレスまたはパスワードが正しくありません"));

        if (!passwordEncoder.matches(request.password(), employee.getPasswordHash())) {
            throw new UnauthorizedException("メールアドレスまたはパスワードが正しくありません");
        }

        String token = jwtTokenProvider.generateToken(
                employee.getId(),
                employee.getEmail(),
                employee.getRole().name(),
                employee.getCompany().getId()
        );

        var employeeInfo = new LoginResponse.EmployeeInfo(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getRole().name(),
                employee.getCompany().getId(),
                employee.getCompany().getName()
        );

        return new LoginResponse(token, employeeInfo);
    }
}
