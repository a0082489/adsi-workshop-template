package com.example.attendance.application;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApplicationService {

    Application create(Application application);

    Page<Application> findByEmployeeId(Long employeeId, ApplicationStatus status, Pageable pageable);

    Page<Application> findPendingByApproverId(Long approverId, Pageable pageable);

    Application approve(Long applicationId, Long approverId);

    Application reject(Long applicationId, Long approverId, String reason);
}
