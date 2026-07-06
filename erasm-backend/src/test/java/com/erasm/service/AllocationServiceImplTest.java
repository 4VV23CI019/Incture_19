package com.erasm.service;

import com.erasm.dto.request.AllocationRequest;
import com.erasm.entity.Allocation;
import com.erasm.entity.Employee;
import com.erasm.entity.Project;
import com.erasm.enums.AllocationStatus;
import com.erasm.exception.AllocationException;
import com.erasm.repository.AllocationRepository;
import com.erasm.repository.EmployeeRepository;
import com.erasm.repository.ProjectRepository;
import com.erasm.service.impl.AllocationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Covers Module 7's core rule: total ACTIVE allocation for an employee must never exceed 100%.
 */
@ExtendWith(MockitoExtension.class)
class AllocationServiceImplTest {

    @Mock private AllocationRepository allocationRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private ProjectRepository projectRepository;

    @InjectMocks
    private AllocationServiceImpl allocationService;

    private Employee employee;
    private Project project;

    @BeforeEach
    void setUp() {
        employee = Employee.builder().id(1L).fullName("Jane Doe").build();
        project = Project.builder().id(10L).projectName("Healthcare Portal").build();
    }

    @Test
    void allocate_succeeds_whenTotalIsExactly100() {
        Allocation existing = Allocation.builder()
                .id(100L).employee(employee).project(project)
                .allocationPercentage(60).status(AllocationStatus.ACTIVE).build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(allocationRepository.findByEmployeeIdAndStatus(1L, AllocationStatus.ACTIVE))
                .thenReturn(List.of(existing));
        when(allocationRepository.save(any(Allocation.class))).thenAnswer(inv -> {
            Allocation a = inv.getArgument(0);
            a.setId(101L);
            return a;
        });

        AllocationRequest request = new AllocationRequest(1L, 10L, 40, null, null);

        var response = allocationService.allocate(request);

        assertEquals(40, response.getAllocationPercentage());
        assertEquals("ACTIVE", response.getStatus());
    }

    @Test
    void allocate_throws_whenTotalWouldExceed100() {
        Allocation existing = Allocation.builder()
                .id(100L).employee(employee).project(project)
                .allocationPercentage(70).status(AllocationStatus.ACTIVE).build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(allocationRepository.findByEmployeeIdAndStatus(1L, AllocationStatus.ACTIVE))
                .thenReturn(List.of(existing));

        AllocationRequest request = new AllocationRequest(1L, 10L, 50, null, null);

        assertThrows(AllocationException.class, () -> allocationService.allocate(request));
    }

    @Test
    void billablePercentage_computesCorrectly() {
        double result = allocationService.getBillablePercentage(1L, 160, 120);
        assertEquals(75.0, result, 0.001);
    }
}
