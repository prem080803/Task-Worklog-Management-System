package com.newgen.task_worklog_management_system.service;

import com.newgen.task_worklog_management_system.dto.EmployeeRequest;
import com.newgen.task_worklog_management_system.dto.EmployeeResponse;
import com.newgen.task_worklog_management_system.enums.EmployeeStatus;

import java.util.List;

public interface EmployeeService {

    EmployeeResponse createEmployee(EmployeeRequest request);

    EmployeeResponse getEmployeeById(Long id);

    List<EmployeeResponse> getAllEmployees();

    EmployeeResponse updateEmployee(Long id, EmployeeRequest request);

    void updateEmployeeStatus(Long id, EmployeeStatus Status);


}