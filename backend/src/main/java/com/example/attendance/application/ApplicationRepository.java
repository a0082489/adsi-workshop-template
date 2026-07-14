package com.example.attendance.application;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Page<Application> findByEmployeeId(Long employeeId, Pageable pageable);

    Page<Application> findByEmployeeIdAndStatus(Long employeeId, ApplicationStatus status, Pageable pageable);

    Page<Application> findByApproverIdAndStatus(Long approverId, ApplicationStatus status, Pageable pageable);
}
