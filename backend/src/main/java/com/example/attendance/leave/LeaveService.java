package com.example.attendance.leave;

import java.util.List;

public interface LeaveService {

    List<LeaveType> getAvailableLeaveTypes(Long companyId);

    List<LeaveBalance> getBalance(Long employeeId, int fiscalYear);

    void consumeLeave(Long employeeId, Long leaveTypeId, int fiscalYear);

    void grantAnnualLeave(Long employeeId);
}
