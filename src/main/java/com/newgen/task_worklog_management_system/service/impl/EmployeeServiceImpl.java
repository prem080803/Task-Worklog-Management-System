package com.newgen.task_worklog_management_system.service.impl;

import com.newgen.task_worklog_management_system.dto.EmployeeRequest;
import com.newgen.task_worklog_management_system.dto.EmployeeResponse;
import com.newgen.task_worklog_management_system.repository.EmployeeRepository;
import com.newgen.task_worklog_management_system.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.newgen.task_worklog_management_system.entity.Employee;
import com.newgen.task_worklog_management_system.exception.BusinessException;
import com.newgen.task_worklog_management_system.mapper.EmployeeMapper;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Override
    public EmployeeResponse createEmployee(EmployeeRequest request) {

        if (employeeRepository.existsByEmployeeCode(request.getEmployeeCode())) {
            throw new BusinessException("Employee code already exists");
        }

        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists");
        }

        Employee employee = EmployeeMapper.toEntity(request);

        Employee savedEmployee = employeeRepository.save(employee);

        return EmployeeMapper.toResponse(savedEmployee);
    }

    @Override
    public EmployeeResponse getEmployeeById(Long id) {
        return null;
    }

    @Override
    public List<EmployeeResponse> getAllEmployees() {
        return null;
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        return null;
    }

    @Override
    public void deleteEmployee(Long id) {

    }
}