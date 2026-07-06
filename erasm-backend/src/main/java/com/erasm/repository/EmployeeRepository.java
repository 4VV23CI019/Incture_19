package com.erasm.repository;

import com.erasm.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByUser_Id(Long userId);

    @Query("select e from Employee e join e.employeeSkills es where es.skill.id = :skillId")
    List<Employee> findBySkillId(Long skillId);
}
