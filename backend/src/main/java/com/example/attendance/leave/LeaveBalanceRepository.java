package com.example.attendance.leave;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {

    List<LeaveBalance> findByEmployeeIdAndFiscalYear(Long employeeId, int fiscalYear);

    Optional<LeaveBalance> findByEmployeeIdAndLeaveTypeIdAndFiscalYear(
            Long employeeId, Long leaveTypeId, int fiscalYear);
}
