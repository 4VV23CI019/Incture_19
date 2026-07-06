package com.erasm.service;

import com.erasm.dto.response.EmployeeResponse;

import java.util.List;

public interface EmployeeService {
    List<EmployeeResponse> getAll();
    EmployeeResponse getById(Long id);
    EmployeeResponse addSkill(Long employeeId, Long skillId, String level, Double years);
    EmployeeResponse update(Long id, String fullName, String department, String designation);
    void delete(Long id);
}
