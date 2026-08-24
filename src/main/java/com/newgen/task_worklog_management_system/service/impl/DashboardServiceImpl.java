package com.newgen.task_worklog_management_system.service.impl;

import com.newgen.task_worklog_management_system.dto.DashboardSummaryResponse;
import com.newgen.task_worklog_management_system.entity.Worklog;
import com.newgen.task_worklog_management_system.enums.EmployeeStatus;
import com.newgen.task_worklog_management_system.enums.TaskStatus;
import com.newgen.task_worklog_management_system.repository.EmployeeRepository;
import com.newgen.task_worklog_management_system.repository.TaskRepository;
import com.newgen.task_worklog_management_system.repository.WorklogRepository;
import com.newgen.task_worklog_management_system.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final EmployeeRepository employeeRepository;
    private final TaskRepository taskRepository;
    private final WorklogRepository worklogRepository;

    public DashboardServiceImpl(
            EmployeeRepository employeeRepository,
            TaskRepository taskRepository,
            WorklogRepository worklogRepository) {

        this.employeeRepository = employeeRepository;
        this.taskRepository = taskRepository;
        this.worklogRepository = worklogRepository;
    }

    @Override
    public DashboardSummaryResponse getSummary() {

        DashboardSummaryResponse response =
                new DashboardSummaryResponse();

        // =====================================================
        // EMPLOYEE METRICS
        // =====================================================

        long totalEmployees =
                employeeRepository.count();

        long activeEmployees =
                employeeRepository.countByStatus(
                        EmployeeStatus.ACTIVE
                );

        long inactiveEmployees =
                employeeRepository.countByStatus(
                        EmployeeStatus.INACTIVE
                );

        response.setTotalEmployees(totalEmployees);
        response.setActiveEmployees(activeEmployees);
        response.setInactiveEmployees(inactiveEmployees);

        // =====================================================
        // TASK METRICS
        // =====================================================

        long totalTasks =
                taskRepository.count();

        long openTasks =
                taskRepository.countByStatus(
                        TaskStatus.OPEN
                );

        long inProgressTasks =
                taskRepository.countByStatus(
                        TaskStatus.IN_PROGRESS
                );

        long completedTasks =
                taskRepository.countByStatus(
                        TaskStatus.COMPLETED
                );

        long cancelledTasks =
                taskRepository.countByStatus(
                        TaskStatus.CANCELLED
                );

        response.setTotalTasks(totalTasks);
        response.setOpenTasks(openTasks);
        response.setInProgressTasks(inProgressTasks);
        response.setCompletedTasks(completedTasks);
        response.setCancelledTasks(cancelledTasks);

        // =====================================================
        // OVERDUE TASKS
        // =====================================================

        List<TaskStatus> excludedStatuses = List.of(
                TaskStatus.COMPLETED,
                TaskStatus.CANCELLED
        );

        long overdueTasks =
                taskRepository
                        .findByDueDateBeforeAndStatusNotIn(
                                LocalDate.now(),
                                excludedStatuses
                        )
                        .size();

        response.setOverdueTasks(overdueTasks);

        // =====================================================
        // WORKLOG HOURS
        // =====================================================

        List<Worklog> worklogs =
                worklogRepository.findAll();

        double totalHoursLogged =
                worklogs.stream()
                        .mapToDouble(Worklog::getHoursWorked)
                        .sum();

        response.setTotalHoursLogged(totalHoursLogged);

        return response;
    }
}