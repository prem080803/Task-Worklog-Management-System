package com.newgen.task_worklog_management_system.service;

import com.newgen.task_worklog_management_system.dto.TaskRequest;
import com.newgen.task_worklog_management_system.dto.TaskResponse;
import com.newgen.task_worklog_management_system.enums.TaskStatus;

import java.util.List;

public interface TaskService {

    TaskResponse createTask(TaskRequest request);

    TaskResponse getTaskById(Long id);

    List<TaskResponse> getAllTasks(
            TaskStatus status,
            Long assignedEmployeeId,
            String sortDirection
    );
    List<TaskResponse> getOverdueTasks();

    TaskResponse updateTask(Long id, TaskRequest request);

    void updateTaskStatus(Long id, TaskStatus status);

    void deleteTask(Long id);
}