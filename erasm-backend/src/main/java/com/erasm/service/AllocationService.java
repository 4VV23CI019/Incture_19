package com.erasm.service;

import com.erasm.dto.request.AllocationRequest;
import com.erasm.dto.response.AllocationResponse;

import java.util.List;

public interface AllocationService {
    AllocationResponse allocate(AllocationRequest request);
    AllocationResponse reallocate(Long allocationId, Integer newPercentage);
    AllocationResponse release(Long allocationId);
    List<AllocationResponse> getAll();
    double getBillablePercentage(Long employeeId, double totalHours, double billableHours);
    double getBenchPercentage(double totalHours, double benchHours);
}
