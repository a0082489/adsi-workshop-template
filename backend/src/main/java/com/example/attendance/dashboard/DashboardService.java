package com.example.attendance.dashboard;

import com.example.attendance.employee.Employee;

public interface DashboardService {

    DashboardData getDashboard(Employee currentUser, String yearMonth);

    record DashboardData(
            double attendanceRate,
            double avgOvertimeHours,
            double leaveUsageRate,
            java.util.List<AlertItem> alerts,
            java.util.List<TrendItem> overtimeTrend
    ) {}

    record AlertItem(String type, String employeeName, String message) {}

    record TrendItem(String yearMonth, double value) {}
}
