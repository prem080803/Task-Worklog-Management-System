package com.newgen.task_worklog_management_system.service.impl;

import com.newgen.task_worklog_management_system.dto.TaskRequest;
import com.newgen.task_worklog_management_system.dto.TaskResponse;
import com.newgen.task_worklog_management_system.entity.Employee;
import com.newgen.task_worklog_management_system.entity.Task;
import com.newgen.task_worklog_management_system.enums.EmployeeStatus;
import com.newgen.task_worklog_management_system.enums.TaskStatus;
import com.newgen.task_worklog_management_system.exception.BusinessException;
import com.newgen.task_worklog_management_system.exception.InvalidTaskStateException;
import com.newgen.task_worklog_management_system.exception.ResourceNotFoundException;
import com.newgen.task_worklog_management_system.mapper.TaskMapper;
import com.newgen.task_worklog_management_system.repository.EmployeeRepository;
import com.newgen.task_worklog_management_system.repository.TaskRepository;
import com.newgen.task_worklog_management_system.repository.WorklogRepository;
import com.newgen.task_worklog_management_system.service.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;
    private final WorklogRepository worklogRepository;

    public TaskServiceImpl(
            TaskRepository taskRepository,
            EmployeeRepository employeeRepository,
            WorklogRepository worklogRepository )  {

        this.taskRepository = taskRepository;
        this.employeeRepository = employeeRepository;
        this.worklogRepository = worklogRepository;
    }

    // =========================================================
    // CREATE TASK
    // =========================================================

    @Override
    public TaskResponse createTask(TaskRequest request) {

        // Check duplicate task code
        if (taskRepository.existsByTaskCode(request.getTaskCode())) {
            throw new BusinessException("Task code already exists");
        }

        // BR-05:
        // Due date must not be before start date
        if (request.getDueDate().isBefore(request.getStartDate())) {
            throw new BusinessException(
                    "Due date cannot be before start date"
            );
        }
        // Find assigned employee
        Employee employee = employeeRepository
                .findById(request.getAssignedEmployeeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with id: "
                                        + request.getAssignedEmployeeId()
                        )
                );

        // BR-01:
        // Only active employees can be assigned tasks
        if (employee.getStatus() != EmployeeStatus.ACTIVE) {
            throw new BusinessException(
                    "Only active employees can be assigned tasks"
            );
        }

        // Convert request to entity
        Task task = TaskMapper.toEntity(request);

        // Assign employee
        task.setAssignedEmployee(employee);

        // New tasks start as OPEN
        task.setStatus(TaskStatus.OPEN);

        // Save task
        Task savedTask = taskRepository.save(task);

        // Convert entity to response
        return TaskMapper.toResponse(savedTask);
    }

    // =========================================================
    // GET TASK BY ID
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with id: " + id
                        )
                );

        return TaskMapper.toResponse(task);
    }

    // =========================================================
    // GET ALL TASKS / FILTER / SORT
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks(
            TaskStatus status,
            Long assignedEmployeeId,
            String sortDirection) {

        List<Task> tasks;

        // Filter by status AND employee
        if (status != null && assignedEmployeeId != null) {

            tasks = taskRepository.findByStatusAndAssignedEmployeeId(
                    status,
                    assignedEmployeeId
            );

        }

        // Filter by status only
        else if (status != null) {

            tasks = taskRepository.findByStatus(status);

        }

        // Filter by employee only
        else if (assignedEmployeeId != null) {

            tasks = taskRepository.findByAssignedEmployeeId(
                    assignedEmployeeId
            );

        }

        // Sort by due date descending
        else if ("desc".equalsIgnoreCase(sortDirection)) {

            tasks = taskRepository.findAllByOrderByDueDateDesc();

        }

        // Default:
        // Sort by due date ascending
        else {

            tasks = taskRepository.findAllByOrderByDueDateAsc();
        }

        return tasks.stream()
                .map(TaskMapper::toResponse)
                .toList();
    }

    // =========================================================
    // UPDATE TASK
    // =========================================================

    @Override
    public TaskResponse updateTask(
            Long id,
            TaskRequest request) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with id: " + id
                        )
                );

        if(task.getStatus() == TaskStatus.CANCELLED || task.getStatus() == TaskStatus.COMPLETED){
            throw new InvalidTaskStateException("Cannot update cancelled or completed task");
        }

        // BR-05:
        // Due date must not be before start date
        if (request.getDueDate().isBefore(request.getStartDate())) {
            throw new BusinessException(
                    "Due date cannot be before start date"
            );
        }


        // Find assigned employee
        Employee employee = employeeRepository
                .findById(request.getAssignedEmployeeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with id: "
                                        + request.getAssignedEmployeeId()
                        )
                );

        // BR-01:
        // Only active employees can be assigned tasks
        if (employee.getStatus() != EmployeeStatus.ACTIVE) {
            throw new BusinessException(
                    "Only active employees can be assigned tasks"
            );
        }

        // Update task fields
        task.setTaskCode(request.getTaskCode());
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStartDate(request.getStartDate());
        task.setDueDate(request.getDueDate());
        task.setAssignedEmployee(employee);

        // Save updated task
        Task updatedTask = taskRepository.save(task);

        return TaskMapper.toResponse(updatedTask);
    }

    // =========================================================
    // UPDATE TASK STATUS
    // =========================================================

    @Override
    public void updateTaskStatus(
            Long id,
            TaskStatus status) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with id: " + id
                        )
                );

        if(task.getStatus() == TaskStatus.CANCELLED || task.getStatus() == TaskStatus.COMPLETED){
            throw new InvalidTaskStateException("Cannot update status of a cancelled or completed task");
        }

        // BR-03:
        // A task must have at least one worklog
        // before it can be marked COMPLETED.
        if (status == TaskStatus.COMPLETED) {

            boolean hasWorklogs =
                    worklogRepository.existsByTaskId(id);

            if (!hasWorklogs) {
                throw new BusinessException(
                        "Task cannot be completed without at least one worklog"
                );
            }
        }

        task.setStatus(status);

        taskRepository.save(task);
    }
    // =========================================================
    // DELETE TASK
    // =========================================================

    @Override
    public void deleteTask(Long id) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with id: " + id
                        )
                );

        // BR-04:
        // A task with worklogs cannot be deleted.
        boolean hasWorklogs =
                worklogRepository.existsByTaskId(id);

        if (hasWorklogs) {
            throw new BusinessException(
                    "Task with worklogs cannot be deleted"
            );
        }

        taskRepository.delete(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getOverdueTasks() {

        List<TaskStatus> excludedStatuses = Arrays.asList(
                TaskStatus.COMPLETED,
                TaskStatus.CANCELLED
        );

        return taskRepository
                .findByDueDateBeforeAndStatusNotIn(
                        LocalDate.now(),
                        excludedStatuses
                )
                .stream()
                .map(TaskMapper::toResponse)
                .toList();
    }
}