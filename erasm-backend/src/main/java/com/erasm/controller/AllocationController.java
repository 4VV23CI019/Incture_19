package com.erasm.controller;

import com.erasm.dto.request.AllocationRequest;
import com.erasm.dto.response.AllocationResponse;
import com.erasm.service.AllocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/allocations")
@RequiredArgsConstructor
public class AllocationController {

    private final AllocationService allocationService;

    @PostMapping
    public ResponseEntity<AllocationResponse> allocate(@Valid @RequestBody AllocationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(allocationService.allocate(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AllocationResponse> reallocate(@PathVariable Long id, @RequestParam Integer percentage) {
        return ResponseEntity.ok(allocationService.reallocate(id, percentage));
    }

    @PutMapping("/{id}/release")
    public ResponseEntity<AllocationResponse> release(@PathVariable Long id) {
        return ResponseEntity.ok(allocationService.release(id));
    }

    @GetMapping
    public ResponseEntity<List<AllocationResponse>> getAll() {
        return ResponseEntity.ok(allocationService.getAll());
    }
}
