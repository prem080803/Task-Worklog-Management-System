package com.newgen.task_worklog_management_system.service.impl;

import com.newgen.task_worklog_management_system.dto.WorklogRequest;
import com.newgen.task_worklog_management_system.dto.WorklogResponse;
import com.newgen.task_worklog_management_system.entity.Task;
import com.newgen.task_worklog_management_system.entity.Worklog;
import com.newgen.task_worklog_management_system.enums.TaskStatus;
import com.newgen.task_worklog_management_system.exception.BusinessException;
import com.newgen.task_worklog_management_system.exception.ResourceNotFoundException;
import com.newgen.task_worklog_management_system.mapper.WorklogMapper;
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

    public WorklogServiceImpl(
            WorklogRepository worklogRepository,
            TaskRepository taskRepository) {

        this.worklogRepository = worklogRepository;
        this.taskRepository = taskRepository;
    }

    // =========================================================
    // CREATE WORKLOG
    // =========================================================

    @Override
    public WorklogResponse createWorklog(
            Long taskId,
            WorklogRequest request) {

        // Find task
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with id: " + taskId
                        )
                );

        // BR-02:
        // No worklogs allowed for completed/cancelled tasks
        if (task.getStatus() == TaskStatus.COMPLETED
                || task.getStatus() == TaskStatus.CANCELLED) {

            throw new BusinessException(
                    "Cannot add worklog to a completed or cancelled task"
            );
        }

        // BR-06:
        // Work date cannot be in the future
        if (request.getWorkDate().isAfter(LocalDate.now())) {

            throw new BusinessException(
                    "Work date cannot be in the future"
            );
        }

        // Get employee assigned to the task
        Long employeeId = task.getAssignedEmployee().getId();

        // Calculate existing hours for this employee/date
        Double existingHours =
                worklogRepository.getTotalHoursForEmployeeOnDate(
                        employeeId,
                        request.getWorkDate()
                );

        if (existingHours == null) {
            existingHours = 0.0;
        }

        // BR-07:
        // Maximum 12 hours per employee per day
        double totalHours =
                existingHours + request.getHoursWorked();

        if (totalHours > MAX_DAILY_HOURS) {

            throw new BusinessException(
                    "Employee cannot log more than 12 hours per day"
            );
        }

        // Convert request to entity
        Worklog worklog = WorklogMapper.toEntity(request);

        // Assign task
        worklog.setTask(task);

        // Save worklog
        Worklog savedWorklog =
                worklogRepository.save(worklog);

        // BR-08:
        // First worklog changes OPEN → IN_PROGRESS
        if (task.getStatus() == TaskStatus.OPEN) {

            task.setStatus(TaskStatus.IN_PROGRESS);

            taskRepository.save(task);
        }

        return WorklogMapper.toResponse(savedWorklog);
    }

    // =========================================================
    // GET WORKLOGS BY TASK
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<WorklogResponse> getWorklogsByTask(Long taskId) {

        // Make sure task exists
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

    // =========================================================
    // UPDATE WORKLOG
    // =========================================================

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

        // BR-02
        if (task.getStatus() == TaskStatus.COMPLETED
                || task.getStatus() == TaskStatus.CANCELLED) {

            throw new BusinessException(
                    "Cannot update worklog for a completed or cancelled task"
            );
        }

        // BR-06
        if (request.getWorkDate().isAfter(LocalDate.now())) {

            throw new BusinessException(
                    "Work date cannot be in the future"
            );
        }

        Long employeeId =
                task.getAssignedEmployee().getId();

        // Existing total includes the current worklog,
        // so subtract it before checking the new value.
        Double existingHours =
                worklogRepository.getTotalHoursForEmployeeOnDate(
                        employeeId,
                        worklog.getWorkDate()
                );

        if (existingHours == null) {
            existingHours = 0.0;
        }

        Double adjustedExistingHours =
                existingHours - worklog.getHoursWorked();

        // If the work date changed, calculate hours
        // for the new date instead.
        if (!worklog.getWorkDate()
                .equals(request.getWorkDate())) {

            adjustedExistingHours =
                    worklogRepository
                            .getTotalHoursForEmployeeOnDate(
                                    employeeId,
                                    request.getWorkDate()
                            );

            if (adjustedExistingHours == null) {
                adjustedExistingHours = 0.0;
            }
        }

        // BR-07
        double totalHours =
                adjustedExistingHours
                        + request.getHoursWorked();

        if (totalHours > MAX_DAILY_HOURS) {

            throw new BusinessException(
                    "Employee cannot log more than 12 hours per day"
            );
        }

        // Update fields
        worklog.setWorkDate(request.getWorkDate());
        worklog.setHoursWorked(request.getHoursWorked());
        worklog.setDescription(request.getDescription());

        Worklog updatedWorklog =
                worklogRepository.save(worklog);

        return WorklogMapper.toResponse(updatedWorklog);
    }

    // =========================================================
    // DELETE WORKLOG
    // =========================================================

    @Override
    public void deleteWorklog(Long id) {

        Worklog worklog = worklogRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Worklog not found with id: " + id
                        )
                );

        Task task = worklog.getTask();

        // BR-02
        if (task.getStatus() == TaskStatus.COMPLETED
                || task.getStatus() == TaskStatus.CANCELLED) {

            throw new BusinessException(
                    "Cannot delete worklog from a completed or cancelled task"
            );
        }

        worklogRepository.delete(worklog);
    }
}