package com.example.attendance.employee;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeService {

    Employee findById(Long id);

    Employee findByEmail(String email);

    Page<Employee> findByCompanyId(Long companyId, Pageable pageable);

    Employee create(Employee employee);

    void updateRole(Long id, Role role, Employee currentUser);

    void updateApprover(Long employeeId, Long approverId);
}
