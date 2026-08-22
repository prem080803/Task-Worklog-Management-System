package com.newgen.task_worklog_management_system.mapper;

import com.newgen.task_worklog_management_system.dto.TaskRequest;
import com.newgen.task_worklog_management_system.dto.TaskResponse;
import com.newgen.task_worklog_management_system.entity.Task;

public class TaskMapper {

    private TaskMapper() {
    }

    public static TaskResponse toResponse(Task task) {

        TaskResponse response = new TaskResponse();

        response.setId(task.getId());
        response.setTaskCode(task.getTaskCode());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setStartDate(task.getStartDate());
        response.setDueDate(task.getDueDate());
        response.setStatus(task.getStatus());
        response.setCreatedDate(task.getCreatedDate());

        if (task.getAssignedEmployee() != null) {
            response.setAssignedEmployeeId(
                    task.getAssignedEmployee().getId()
            );

            response.setAssignedEmployeeName(
                    task.getAssignedEmployee().getFullName()
            );
        }

        return response;
    }

    public static Task toEntity(TaskRequest request) {

        Task task = new Task();

        task.setTaskCode(request.getTaskCode());
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStartDate(request.getStartDate());
        task.setDueDate(request.getDueDate());

        return task;
    }
}