package com.example.attendance.report;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonthlyReportRepository extends JpaRepository<MonthlyReport, Long> {

    Optional<MonthlyReport> findByEmployeeIdAndYearMonth(Long employeeId, String yearMonth);

    List<MonthlyReport> findByEmployeeIdAndYearMonthIn(Long employeeId, List<String> yearMonths);
}
