package com.newgen.task_worklog_management_system.service.impl;

import com.newgen.task_worklog_management_system.dto.WorklogRequest;
import com.newgen.task_worklog_management_system.dto.WorklogResponse;
import com.newgen.task_worklog_management_system.entity.Employee;
import com.newgen.task_worklog_management_system.entity.Task;
import com.newgen.task_worklog_management_system.entity.Worklog;
import com.newgen.task_worklog_management_system.enums.TaskStatus;
import com.newgen.task_worklog_management_system.exception.BusinessException;
import com.newgen.task_worklog_management_system.exception.ResourceNotFoundException;
import com.newgen.task_worklog_management_system.mapper.WorklogMapper;
import com.newgen.task_worklog_management_system.repository.EmployeeRepository;
import com.newgen.task_worklog_management_system.repository.TaskRepository;
import com.newgen.task_worklog_management_system.repository.WorklogRepository;
import com.newgen.task_worklog_management_system.service.WorklogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class WorklogServiceImpl implements WorklogService {

    private static final double MAX_DAILY_HOURS = 12.0;

    private final WorklogRepository worklogRepository;
    private final TaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;

    public WorklogServiceImpl(
            WorklogRepository worklogRepository,
            TaskRepository taskRepository,
            EmployeeRepository employeeRepository) {

        this.worklogRepository = worklogRepository;
        this.taskRepository = taskRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public WorklogResponse createWorklog(
            Long taskId,
            WorklogRequest request) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with id: " + taskId
                        )
                );

        if (task.getStatus() == TaskStatus.COMPLETED
                || task.getStatus() == TaskStatus.CANCELLED) {

            throw new BusinessException(
                    "Cannot add worklog to a completed or cancelled task"
            );
        }

        if (request.getWorkDate().isAfter(LocalDate.now())) {

            throw new BusinessException(
                    "Work date cannot be in the future"
            );
        }

        Employee employee = task.getAssignedEmployee();
        if (employee == null || employee.getId() == null) {
            throw new BusinessException("Task must have an assigned employee");
        }

        Double existingHours =
                worklogRepository.getTotalHoursForEmployeeOnDate(
                        employee.getId(),
                        request.getWorkDate()
                );

        if (existingHours == null) {
            existingHours = 0.0;
        }

        double totalHours = existingHours + request.getHoursWorked();

        if (totalHours > MAX_DAILY_HOURS) {

            throw new BusinessException(
                    "Employee cannot log more than 12 hours per day"
            );
        }

        Worklog worklog = WorklogMapper.toEntity(request);
        worklog.setTask(task);
        worklog.setEmployee(employee);

        Worklog savedWorklog = worklogRepository.save(worklog);

        if (task.getStatus() == TaskStatus.OPEN) {
            task.setStatus(TaskStatus.IN_PROGRESS);
            taskRepository.save(task);
        }

        return WorklogMapper.toResponse(savedWorklog);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorklogResponse> getWorklogsByTask(Long taskId) {

        if (!taskRepository.existsById(taskId)) {
            throw new ResourceNotFoundException(
                    "Task not found with id: " + taskId
            );
        }

        return worklogRepository
                .findByTaskIdOrderByWorkDateDesc(taskId)
                .stream()
                .map(WorklogMapper::toResponse)
                .toList();
    }

    @Override
    public WorklogResponse updateWorklog(
            Long id,
            WorklogRequest request) {

        Worklog worklog = worklogRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Worklog not found with id: " + id
                        )
                );

        Task task = worklog.getTask();

        if (task.getStatus() == TaskStatus.COMPLETED
                || task.getStatus() == TaskStatus.CANCELLED) {

            throw new BusinessException(
                    "Cannot update worklog for a completed or cancelled task"
            );
        }

        if (request.getWorkDate().isAfter(LocalDate.now())) {

            throw new BusinessException(
                    "Work date cannot be in the future"
            );
        }

        Employee employee = worklog.getEmployee();
        if (employee == null || employee.getId() == null) {
            throw new BusinessException(
                    "Worklog does not have a recorded logging employee"
            );
        }

        Double existingHours =
                worklogRepository.getTotalHoursForEmployeeOnDate(
                        employee.getId(),
                        request.getWorkDate()
                );

        if (existingHours == null) {
            existingHours = 0.0;
        }

        double adjustedExistingHours = existingHours;

        if (worklog.getWorkDate().equals(request.getWorkDate())) {
            adjustedExistingHours -= worklog.getHoursWorked();
        }

        double totalHours =
                adjustedExistingHours + request.getHoursWorked();

        if (totalHours > MAX_DAILY_HOURS) {

            throw new BusinessException(
                    "Employee cannot log more than 12 hours per day"
            );
        }

        worklog.setWorkDate(request.getWorkDate());
        worklog.setHoursWorked(request.getHoursWorked());
        worklog.setDescription(request.getDescription());

        Worklog updatedWorklog = worklogRepository.save(worklog);

        return WorklogMapper.toResponse(updatedWorklog);
    }

    @Override
    public void deleteWorklog(Long id) {

        Worklog worklog = worklogRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Worklog not found with id: " + id
                        )
                );

        Task task = worklog.getTask();

        if (task.getStatus() == TaskStatus.COMPLETED
                || task.getStatus() == TaskStatus.CANCELLED) {

            throw new BusinessException(
                    "Cannot delete worklog from a completed or cancelled task"
            );
        }

        worklogRepository.delete(worklog);
    }
}
