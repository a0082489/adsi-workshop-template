package com.example.attendance.auth.dto;

public record LoginResponse(
        String token,
        EmployeeInfo employee
) {
    public record EmployeeInfo(
            Long id,
            String name,
            String email,
            String role,
            Long companyId,
            String companyName
    ) {}
}
