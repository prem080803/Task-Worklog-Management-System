package com.newgen.task_worklog_management_system.entity;

import com.newgen.task_worklog_management_system.enums.EmployeeStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "employees",
        uniqueConstraints ={
                @UniqueConstraint(columnNames = "employeeCode"),
                @UniqueConstraint(columnNames = "email")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String employeeCode;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String department;

    @Column(nullable = false)
    private String designation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmployeeStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdDate;


    @PrePersist
    public void prePersist() {
        createdDate = LocalDateTime.now();

        if (status == null) {
            status = EmployeeStatus.ACTIVE;
        }
    }

}