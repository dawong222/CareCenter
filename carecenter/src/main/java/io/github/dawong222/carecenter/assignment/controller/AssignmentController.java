package io.github.dawong222.carecenter.assignment.controller;

import io.github.dawong222.carecenter.assignment.dto.AssignmentCreateRequest;
import io.github.dawong222.carecenter.assignment.dto.AssignmentResponse;
import io.github.dawong222.carecenter.assignment.service.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping("/assignments")
    public ResponseEntity<AssignmentResponse> create(@Valid @RequestBody AssignmentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assignmentService.create(request));
    }

    @GetMapping("/assignments")
    public ResponseEntity<List<AssignmentResponse>> findAll() {
        return ResponseEntity.ok(assignmentService.findAll());
    }

    @GetMapping("/assignments/{id}")
    public ResponseEntity<AssignmentResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.findById(id));
    }

    @DeleteMapping("/assignments/{id}")
    public ResponseEntity<AssignmentResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.cancel(id));
    }

    // 일정 보드: GET /schedule-board?startDate=2025-01-01&endDate=2025-01-31
    @GetMapping("/schedule-board")
    public ResponseEntity<List<AssignmentResponse>> scheduleBoard(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(assignmentService.findScheduleBoard(startDate, endDate));
    }
}
