package io.github.dawong222.carecenter.carerecord.controller;

import io.github.dawong222.carecenter.carerecord.dto.CareRecordCreateRequest;
import io.github.dawong222.carecenter.carerecord.dto.CareRecordResponse;
import io.github.dawong222.carecenter.carerecord.dto.DailySummaryResponse;
import io.github.dawong222.carecenter.carerecord.service.CareRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/assignments/{assignmentId}/care-records")
@RequiredArgsConstructor
public class CareRecordController {

    private final CareRecordService careRecordService;

    @PostMapping
    public ResponseEntity<CareRecordResponse> create(
            @PathVariable Long assignmentId,
            @RequestBody @Valid CareRecordCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(careRecordService.create(assignmentId, request));
    }

    @GetMapping
    public List<CareRecordResponse> findByDate(
            @PathVariable Long assignmentId,
            @RequestParam LocalDate date) {
        return careRecordService.findByDate(assignmentId, date);
    }

    @GetMapping("/summary")
    public DailySummaryResponse getSummary(
            @PathVariable Long assignmentId,
            @RequestParam LocalDate date) {
        return careRecordService.getSummary(assignmentId, date);
    }
}
