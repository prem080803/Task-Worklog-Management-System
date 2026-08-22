package com.newgen.task_worklog_management_system.mapper;

import com.newgen.task_worklog_management_system.dto.EmployeeRequest;
import com.newgen.task_worklog_management_system.dto.EmployeeResponse;
import com.newgen.task_worklog_management_system.entity.Employee;
import com.newgen.task_worklog_management_system.enums.EmployeeStatus;

public class EmployeeMapper {

    public static Employee toEntity(EmployeeRequest request) {
        return Employee.builder()
                .employeeCode(request.getEmployeeCode())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .department(request.getDepartment())
                .designation(request.getDesignation())
                .status(EmployeeStatus.ACTIVE)
                .build();
    }

    public static EmployeeResponse toResponse(Employee employee){
        return EmployeeResponse.builder()
                .id(employee.getId())
                .employeeCode(employee.getEmployeeCode())
                .fullName(employee.getFullName())
                .email(employee.getEmail())
                .department(employee.getDepartment())
                .designation(employee.getDesignation())
                .status(employee.getStatus())
                .createdDate(employee.getCreatedDate())
                .build();
    }
}
