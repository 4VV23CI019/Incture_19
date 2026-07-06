package com.erasm.service.impl;

import com.erasm.dto.request.AllocationRequest;
import com.erasm.dto.response.AllocationResponse;
import com.erasm.entity.Allocation;
import com.erasm.entity.Employee;
import com.erasm.entity.Project;
import com.erasm.enums.AllocationStatus;
import com.erasm.exception.AllocationException;
import com.erasm.exception.ProjectNotFoundException;
import com.erasm.exception.UserNotFoundException;
import com.erasm.repository.AllocationRepository;
import com.erasm.repository.EmployeeRepository;
import com.erasm.repository.ProjectRepository;
import com.erasm.service.AllocationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Module 7 (Resource Allocation) + Module 8 (Utilization Dashboard).
 *
 * Core business rule: an employee's ACTIVE allocations must never sum to more than 100%.
 *   Project A = 60% + Project B = 40% -> 100% -> allowed
 *   Project A = 70% + Project B = 50% -> 120% -> rejected
 */
@Service
@RequiredArgsConstructor
public class AllocationServiceImpl implements AllocationService {

    private static final Logger log = LoggerFactory.getLogger(AllocationServiceImpl.class);
    private static final int MAX_ALLOCATION_PERCENTAGE = 100;

    private final AllocationRepository allocationRepository;
    private final EmployeeRepository employeeRepository;
    private final ProjectRepository projectRepository;

    @Override
    @Transactional
    @PreAuthorize("hasRole('RESOURCE_MANAGER')")
    public AllocationResponse allocate(AllocationRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new UserNotFoundException("Employee not found: " + request.getEmployeeId()));
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ProjectNotFoundException("Project not found: " + request.getProjectId()));

        int currentTotal = currentActiveAllocationTotal(employee.getId());
        int newTotal = currentTotal + request.getAllocationPercentage();

        if (newTotal > MAX_ALLOCATION_PERCENTAGE) {
            // WARN: Invalid Request, per Logging Requirements.
            log.warn("Allocation rejected: employeeId={} currentTotal={}% requested={}% wouldTotal={}%",
                    employee.getId(), currentTotal, request.getAllocationPercentage(), newTotal);
            throw new AllocationException(
                    "Employee allocation would exceed 100%% (current=" + currentTotal
                            + "%, requested=" + request.getAllocationPercentage() + "%)");
        }

        Allocation allocation = Allocation.builder()
                .employee(employee)
                .project(project)
                .allocationPercentage(request.getAllocationPercentage())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(AllocationStatus.ACTIVE)
                .build();
        allocation = allocationRepository.save(allocation);

        // INFO: Resource Allocation, per Logging Requirements.
        log.info("Resource allocated: employeeId={} projectId={} percentage={}%",
                employee.getId(), project.getId(), request.getAllocationPercentage());

        return toResponse(allocation);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('RESOURCE_MANAGER')")
    public AllocationResponse reallocate(Long allocationId, Integer newPercentage) {
        Allocation allocation = findAllocation(allocationId);

        int totalExcludingThis = currentActiveAllocationTotal(allocation.getEmployee().getId()) - allocation.getAllocationPercentage();
        int newTotal = totalExcludingThis + newPercentage;

        if (newTotal > MAX_ALLOCATION_PERCENTAGE) {
            log.warn("Reallocation rejected: allocationId={} wouldTotal={}%", allocationId, newTotal);
            throw new AllocationException("Reallocation would exceed 100% total allocation (would total " + newTotal + "%)");
        }

        allocation.setAllocationPercentage(newPercentage);
        log.info("Resource reallocated: allocationId={} newPercentage={}%", allocationId, newPercentage);
        return toResponse(allocationRepository.save(allocation));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('RESOURCE_MANAGER')")
    public AllocationResponse release(Long allocationId) {
        Allocation allocation = findAllocation(allocationId);
        allocation.setStatus(AllocationStatus.RELEASED);
        log.info("Resource released: allocationId={} employeeId={}", allocationId, allocation.getEmployee().getId());
        return toResponse(allocationRepository.save(allocation));
    }

    @Override
    public List<AllocationResponse> getAll() {
        return allocationRepository.findAll().stream().map(this::toResponse).toList();
    }

    // Module 8: Billable % = (Billable Hours / Total Hours) x 100
    @Override
    public double getBillablePercentage(Long employeeId, double totalHours, double billableHours) {
        if (totalHours <= 0) return 0.0;
        return (billableHours / totalHours) * 100;
    }

    // Module 8: Bench % = (Bench Hours / Total Hours) x 100
    @Override
    public double getBenchPercentage(double totalHours, double benchHours) {
        if (totalHours <= 0) return 0.0;
        return (benchHours / totalHours) * 100;
    }

    private int currentActiveAllocationTotal(Long employeeId) {
        return allocationRepository.findByEmployeeIdAndStatus(employeeId, AllocationStatus.ACTIVE)
                .stream()
                .mapToInt(Allocation::getAllocationPercentage)
                .sum();
    }

    private Allocation findAllocation(Long id) {
        return allocationRepository.findById(id)
                .orElseThrow(() -> new AllocationException("Allocation not found: " + id));
    }

    private AllocationResponse toResponse(Allocation a) {
        return AllocationResponse.builder()
                .id(a.getId())
                .employeeId(a.getEmployee().getId())
                .employeeName(a.getEmployee().getFullName())
                .projectId(a.getProject().getId())
                .projectName(a.getProject().getProjectName())
                .allocationPercentage(a.getAllocationPercentage())
                .startDate(a.getStartDate())
                .endDate(a.getEndDate())
                .status(a.getStatus().name())
                .build();
    }
}
