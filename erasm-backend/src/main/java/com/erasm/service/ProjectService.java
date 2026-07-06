package com.erasm.service;

import com.erasm.dto.request.ProjectRequest;
import com.erasm.dto.response.ProjectResponse;

import java.util.List;

public interface ProjectService {
    ProjectResponse create(ProjectRequest request);
    ProjectResponse update(Long id, ProjectRequest request);
    ProjectResponse close(Long id);
    List<ProjectResponse> getAll();
    ProjectResponse getById(Long id);
}
