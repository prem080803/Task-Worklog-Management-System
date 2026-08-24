package com.newgen.task_worklog_management_system.repository;

import com.newgen.task_worklog_management_system.entity.Worklog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WorklogRepository extends JpaRepository<Worklog, Long> {

    List<Worklog> findByTaskId(Long taskId);

    boolean existsByTaskId(Long taskId);

    List<Worklog> findByTaskIdOrderByWorkDateDesc(Long taskId);

    @Query("""
            SELECT COALESCE(SUM(w.hoursWorked), 0)
            FROM Worklog w
            WHERE w.task.assignedEmployee.id = :employeeId
            AND w.workDate = :workDate
            """)
    Double getTotalHoursForEmployeeOnDate(
            @Param("employeeId") Long employeeId,
            @Param("workDate") LocalDate workDate
    );
}