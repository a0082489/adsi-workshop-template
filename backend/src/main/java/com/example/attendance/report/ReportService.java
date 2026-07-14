package com.example.attendance.report;

public interface ReportService {

    MonthlyReport generateMonthlyReport(Long employeeId, String yearMonth);

    byte[] exportCsv(String yearMonth, String scope, Long employeeId);

    byte[] exportPdf(String yearMonth, String scope, Long employeeId);
}
