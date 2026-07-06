package com.erasm.service.impl;

import com.erasm.dto.request.ProjectRequest;
import com.erasm.dto.response.ProjectResponse;
import com.erasm.entity.Project;
import com.erasm.enums.ProjectStatus;
import com.erasm.exception.ProjectNotFoundException;
import com.erasm.repository.ProjectRepository;
import com.erasm.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectServiceImpl.class);

    private final ProjectRepository projectRepository;

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('DELIVERY_MANAGER','ADMIN')")
    public ProjectResponse create(ProjectRequest request) {
        Project project = Project.builder()
                .projectName(request.getProjectName())
                .clientName(request.getClientName())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .technologyStack(request.getTechnologyStack())
                .budget(request.getBudget())
                .status(ProjectStatus.ACTIVE)
                .build();
        project = projectRepository.save(project);

        // Module: Logging Requirements -> INFO: Project Creation.
        log.info("Project created: id={} name={} client={}", project.getId(), project.getProjectName(), project.getClientName());
        return toResponse(project);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('DELIVERY_MANAGER','ADMIN')")
    public ProjectResponse update(Long id, ProjectRequest request) {
        Project project = findProject(id);
        project.setProjectName(request.getProjectName());
        project.setClientName(request.getClientName());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setTechnologyStack(request.getTechnologyStack());
        project.setBudget(request.getBudget());
        return toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('DELIVERY_MANAGER','ADMIN')")
    public ProjectResponse close(Long id) {
        Project project = findProject(id);
        project.setStatus(ProjectStatus.CLOSED);
        log.info("Project closed: id={}", id);
        return toResponse(projectRepository.save(project));
    }

    @Override
    public List<ProjectResponse> getAll() {
        return projectRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public ProjectResponse getById(Long id) {
        return toResponse(findProject(id));
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found: " + id));
    }

    private ProjectResponse toResponse(Project p) {
        return ProjectResponse.builder()
                .id(p.getId())
                .projectName(p.getProjectName())
                .clientName(p.getClientName())
                .startDate(p.getStartDate())
                .endDate(p.getEndDate())
                .technologyStack(p.getTechnologyStack())
                .budget(p.getBudget())
                .status(p.getStatus().name())
                .build();
    }
}
