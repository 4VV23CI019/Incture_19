package com.erasm.controller;

import com.erasm.dto.response.EmployeeResponse;
import com.erasm.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> getAll() {
        return ResponseEntity.ok(employeeService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getById(id));
    }

    @PostMapping("/{id}/skills")
    public ResponseEntity<EmployeeResponse> addSkill(@PathVariable Long id,
                                                       @RequestParam Long skillId,
                                                       @RequestParam String level,
                                                       @RequestParam(required = false) Double years) {
        return ResponseEntity.ok(employeeService.addSkill(id, skillId, level, years));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponse> update(@PathVariable Long id,
                                                     @RequestParam(required = false) String fullName,
                                                     @RequestParam(required = false) String department,
                                                     @RequestParam(required = false) String designation) {
        return ResponseEntity.ok(employeeService.update(id, fullName, department, designation));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
