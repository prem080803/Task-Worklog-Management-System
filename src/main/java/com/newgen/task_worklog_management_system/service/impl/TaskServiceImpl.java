package com.newgen.task_worklog_management_system.service.impl;

import com.newgen.task_worklog_management_system.dto.TaskRequest;
import com.newgen.task_worklog_management_system.dto.TaskResponse;
import com.newgen.task_worklog_management_system.entity.Employee;
import com.newgen.task_worklog_management_system.entity.Task;
import com.newgen.task_worklog_management_system.enums.EmployeeStatus;
import com.newgen.task_worklog_management_system.enums.TaskStatus;
import com.newgen.task_worklog_management_system.exception.BusinessException;
import com.newgen.task_worklog_management_system.exception.ResourceNotFoundException;
import com.newgen.task_worklog_management_system.mapper.TaskMapper;
import com.newgen.task_worklog_management_system.repository.EmployeeRepository;
import com.newgen.task_worklog_management_system.repository.TaskRepository;
import com.newgen.task_worklog_management_system.service.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;

    public TaskServiceImpl(
            TaskRepository taskRepository,
            EmployeeRepository employeeRepository) {
        this.taskRepository = taskRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public TaskResponse createTask(TaskRequest request) {

        // Check duplicate task code
        if (taskRepository.existsByTaskCode(request.getTaskCode())) {
            throw new BusinessException("Task code already exists");
        }

        // BR-05: Due date must not be before start date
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

        // BR-01: Only active employees can be assigned
        if (employee.getStatus() != EmployeeStatus.ACTIVE) {
            throw new BusinessException(
                    "Only active employees can be assigned tasks"
            );
        }

        // Convert request to entity
        Task task = TaskMapper.toEntity(request);

        // Assign employee
        task.setAssignedEmployee(employee);

        // Default status
        task.setStatus(TaskStatus.OPEN);

        // Save
        Task savedTask = taskRepository.save(task);

        return TaskMapper.toResponse(savedTask);
    }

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

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks() {

        return taskRepository.findAll()
                .stream()
                .map(TaskMapper::toResponse)
                .toList();
    }

    @Override
    public TaskResponse updateTask(Long id, TaskRequest request) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with id: " + id
                        )
                );

        // BR-05
        if (request.getDueDate().isBefore(request.getStartDate())) {
            throw new BusinessException(
                    "Due date cannot be before start date"
            );
        }

        Employee employee = employeeRepository
                .findById(request.getAssignedEmployeeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with id: "
                                        + request.getAssignedEmployeeId()
                        )
                );

        // BR-01
        if (employee.getStatus() != EmployeeStatus.ACTIVE) {
            throw new BusinessException(
                    "Only active employees can be assigned tasks"
            );
        }

        task.setTaskCode(request.getTaskCode());
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStartDate(request.getStartDate());
        task.setDueDate(request.getDueDate());
        task.setAssignedEmployee(employee);

        Task updatedTask = taskRepository.save(task);

        return TaskMapper.toResponse(updatedTask);
    }

    @Override
    public void updateTaskStatus(Long id, TaskStatus status) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with id: " + id
                        )
                );

        task.setStatus(status);

        taskRepository.save(task);
    }

    @Override
    public void deleteTask(Long id) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with id: " + id
                        )
                );

        taskRepository.delete(task);
    }
}