package com.erasm.repository;

import com.erasm.entity.Allocation;
import com.erasm.enums.AllocationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AllocationRepository extends JpaRepository<Allocation, Long> {

    List<Allocation> findByEmployeeIdAndStatus(Long employeeId, AllocationStatus status);

    List<Allocation> findByProjectId(Long projectId);

    List<Allocation> findByEmployeeId(Long employeeId);
}
