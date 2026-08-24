package com.newgen.task_worklog_management_system.service;

import com.newgen.task_worklog_management_system.dto.WorklogRequest;
import com.newgen.task_worklog_management_system.dto.WorklogResponse;

import java.util.List;

public interface WorklogService {

    WorklogResponse createWorklog(Long taskId, WorklogRequest request);

    List<WorklogResponse> getWorklogsByTask(Long taskId);

    WorklogResponse updateWorklog(Long id, WorklogRequest request);

    void deleteWorklog(Long id);
}