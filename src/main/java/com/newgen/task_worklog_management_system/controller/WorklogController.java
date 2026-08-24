package com.newgen.task_worklog_management_system.controller;

import com.newgen.task_worklog_management_system.dto.WorklogRequest;
import com.newgen.task_worklog_management_system.dto.WorklogResponse;
import com.newgen.task_worklog_management_system.service.WorklogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class WorklogController {

    private final WorklogService worklogService;

    public WorklogController(WorklogService worklogService) {
        this.worklogService = worklogService;
    }

    // =========================================================
    // CREATE WORKLOG
    // =========================================================

    @PostMapping("/tasks/{taskId}/worklogs")
    public ResponseEntity<WorklogResponse> createWorklog(
            @PathVariable Long taskId,
            @Valid @RequestBody WorklogRequest request) {

        WorklogResponse response =
                worklogService.createWorklog(taskId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =========================================================
    // GET WORKLOGS FOR TASK
    // =========================================================

    @GetMapping("/tasks/{taskId}/worklogs")
    public ResponseEntity<List<WorklogResponse>> getWorklogsByTask(
            @PathVariable Long taskId) {

        return ResponseEntity.ok(
                worklogService.getWorklogsByTask(taskId)
        );
    }

    // =========================================================
    // UPDATE WORKLOG
    // =========================================================

    @PutMapping("/worklogs/{id}")
    public ResponseEntity<WorklogResponse> updateWorklog(
            @PathVariable Long id,
            @Valid @RequestBody WorklogRequest request) {

        return ResponseEntity.ok(
                worklogService.updateWorklog(id, request)
        );
    }


    // DELETE WORKLOG


    @DeleteMapping("/worklogs/{id}")
    public ResponseEntity<Void> deleteWorklog(
            @PathVariable Long id) {

        worklogService.deleteWorklog(id);

        return ResponseEntity.noContent().build();
    }
}