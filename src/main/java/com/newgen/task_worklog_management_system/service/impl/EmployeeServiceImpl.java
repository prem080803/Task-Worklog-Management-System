package com.newgen.task_worklog_management_system.service.impl;

import com.newgen.task_worklog_management_system.dto.EmployeeRequest;
import com.newgen.task_worklog_management_system.dto.EmployeeResponse;
import com.newgen.task_worklog_management_system.exception.ResourceNotFoundException;
import com.newgen.task_worklog_management_system.repository.EmployeeRepository;
import com.newgen.task_worklog_management_system.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.jpa.autoconfigure.EntityManagerFactoryDependsOnPostProcessor;
import org.springframework.stereotype.Service;
import com.newgen.task_worklog_management_system.entity.Employee;
import com.newgen.task_worklog_management_system.exception.BusinessException;
import com.newgen.task_worklog_management_system.mapper.EmployeeMapper;
import com.newgen.task_worklog_management_system.enums.EmployeeStatus;
import com.newgen.task_worklog_management_system.entity.Employee;
import com.newgen.task_worklog_management_system.exception.ResourceNotFoundException;
import java.util.List;
import com.newgen.task_worklog_management_system.exception.ResourceNotFoundException;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EntityManagerFactoryDependsOnPostProcessor entityManagerFactoryDependsOnPostProcessor;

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

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with id: " + id

                        )
                );
        return EmployeeMapper.toResponse(employee);
    }

    @Override
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + id
                )
                );
        if(!employee.getEmployeeCode().equals(request.getEmployeeCode())
                && employeeRepository.existsByEmployeeCode(request.getEmployeeCode())) {

            throw new BusinessException("Employee code already exists");
        }
        if (!employee.getEmail().equals(request.getEmail())
                && employeeRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists");
        }

        employee.setEmployeeCode(request.getEmployeeCode());
        employee.setFullName(request.getFullName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(request.getDepartment());
        employee.setDesignation(request.getDesignation());

        Employee updateEmployee = employeeRepository.save(employee);

        return EmployeeMapper.toResponse(updateEmployee);
    }
    @Override
    public void updateEmployeeStatus(Long id, EmployeeStatus status) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with id: " + id
                        )
                );

        employee.setStatus(status);

        employeeRepository.save(employee);
    }

}