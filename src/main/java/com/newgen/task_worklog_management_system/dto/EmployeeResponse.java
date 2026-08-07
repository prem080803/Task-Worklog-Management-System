package com.newgen.task_worklog_management_system.dto;

import com.newgen.task_worklog_management_system.enums.EmployeeStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder

public class EmployeeResponse {
    private Long id;

    private String employeeCode;

    private String fullName;

    private  String email;

    private String department;

    private String designation;

    private EmployeeStatus status;

    private LocalDateTime createdDate;

}
