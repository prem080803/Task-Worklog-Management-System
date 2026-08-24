package com.newgen.task_worklog_management_system.repository;


import com.newgen.task_worklog_management_system.entity.Task;
import com.newgen.task_worklog_management_system.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long>{

    Optional<Task> findByTaskCode(String taskCode);

    boolean existsByTaskCode(String taskCode);

    List<Task> findByStatus(TaskStatus status);

    List<Task> findByAssignedEmployeeId(Long employeeId);

    List<Task> findByStatusAndAssignedEmployeeId(
            TaskStatus status,
            Long employeeId
    );
    List<Task> findAllByOrderByDueDateAsc();

    List<Task> findAllByOrderByDueDateDesc();

    List<Task> findByDueDateBeforeAndStatusNotIn(
            java.time.LocalDate date,
            List<TaskStatus> statuses
    );
    long countByStatus(TaskStatus status);
}
