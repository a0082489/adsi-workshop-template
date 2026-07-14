package com.example.attendance.leave;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, Long> {

    @Query("SELECT lt FROM LeaveType lt WHERE lt.active = true " +
           "AND (lt.company IS NULL OR lt.company.id = :companyId)")
    List<LeaveType> findAvailableByCompanyId(@Param("companyId") Long companyId);

    List<LeaveType> findByCategory(LeaveCategory category);
}
