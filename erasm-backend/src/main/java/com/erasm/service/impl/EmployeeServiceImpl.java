package com.erasm.service.impl;

import com.erasm.dto.response.EmployeeResponse;
import com.erasm.dto.response.EmployeeSkillResponse;
import com.erasm.entity.Employee;
import com.erasm.entity.EmployeeSkill;
import com.erasm.entity.Skill;
import com.erasm.enums.SkillLevel;
import com.erasm.exception.SkillNotFoundException;
import com.erasm.exception.UserNotFoundException;
import com.erasm.repository.EmployeeRepository;
import com.erasm.repository.EmployeeSkillRepository;
import com.erasm.repository.SkillRepository;
import com.erasm.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final SkillRepository skillRepository;
    private final EmployeeSkillRepository employeeSkillRepository;

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAll() {
        return employeeRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getById(Long id) {
        return toResponse(findEmployee(id));
    }

    @Override
    @Transactional
    public EmployeeResponse addSkill(Long employeeId, Long skillId, String level, Double years) {
        Employee employee = findEmployee(employeeId);
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new SkillNotFoundException("Skill not found: " + skillId));

        EmployeeSkill employeeSkill = employeeSkillRepository
                .findByEmployeeIdAndSkillId(employeeId, skillId)
                .orElse(EmployeeSkill.builder().employee(employee).skill(skill).build());

        employeeSkill.setLevel(SkillLevel.valueOf(level.toUpperCase()));
        employeeSkill.setYearsOfExperience(years);
        employeeSkillRepository.save(employeeSkill);

        return toResponse(findEmployee(employeeId));
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    public EmployeeResponse update(Long id, String fullName, String department, String designation) {
        Employee employee = findEmployee(id);
        if (fullName != null) employee.setFullName(fullName);
        if (department != null) employee.setDepartment(department);
        if (designation != null) employee.setDesignation(designation);
        return toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        Employee employee = findEmployee(id);
        employeeRepository.delete(employee);
    }

    private Employee findEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Employee not found: " + id));
    }

    private EmployeeResponse toResponse(Employee e) {
        List<EmployeeSkillResponse> skills = e.getEmployeeSkills().stream()
                .map(es -> EmployeeSkillResponse.builder()
                        .skillId(es.getSkill().getId())
                        .skillName(es.getSkill().getName())
                        .level(es.getLevel().name())
                        .yearsOfExperience(es.getYearsOfExperience())
                        .build())
                .toList();

        return EmployeeResponse.builder()
                .id(e.getId())
                .fullName(e.getFullName())
                .email(e.getUser() != null ? e.getUser().getEmail() : null)
                .department(e.getDepartment())
                .designation(e.getDesignation())
                .skills(skills)
                .build();
    }
}