package com.newgen.task_worklog_management_system.mapper;

import com.newgen.task_worklog_management_system.dto.WorklogRequest;
import com.newgen.task_worklog_management_system.dto.WorklogResponse;
import com.newgen.task_worklog_management_system.entity.Worklog;

public class WorklogMapper {

    private WorklogMapper() {
    }

    public static Worklog toEntity(WorklogRequest request) {

        Worklog worklog = new Worklog();

        worklog.setWorkDate(request.getWorkDate());
        worklog.setHoursWorked(request.getHoursWorked());
        worklog.setDescription(request.getDescription());

        return worklog;
    }

    public static WorklogResponse toResponse(Worklog worklog) {

        WorklogResponse response = new WorklogResponse();

        response.setId(worklog.getId());
        response.setWorkDate(worklog.getWorkDate());
        response.setHoursWorked(worklog.getHoursWorked());
        response.setDescription(worklog.getDescription());
        response.setCreatedDate(worklog.getCreatedDate());

        if (worklog.getTask() != null) {

            response.setTaskId(
                    worklog.getTask().getId()
            );

            response.setTaskCode(
                    worklog.getTask().getTaskCode()
            );

            if (worklog.getTask().getAssignedEmployee() != null) {

                response.setEmployeeId(
                        worklog.getTask()
                                .getAssignedEmployee()
                                .getId()
                );

                response.setEmployeeName(
                        worklog.getTask()
                                .getAssignedEmployee()
                                .getFullName()
                );
            }
        }

        return response;
    }
}