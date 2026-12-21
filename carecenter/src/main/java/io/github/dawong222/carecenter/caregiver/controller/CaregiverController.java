package io.github.dawong222.carecenter.caregiver.controller;

import io.github.dawong222.carecenter.caregiver.dto.*;
import io.github.dawong222.carecenter.caregiver.service.CaregiverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/caregivers")
@RequiredArgsConstructor
public class CaregiverController {

    private final CaregiverService caregiverService;

    @PostMapping
    public ResponseEntity<CaregiverResponse> create(@Valid @RequestBody CaregiverCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(caregiverService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<CaregiverResponse>> findAll() {
        return ResponseEntity.ok(caregiverService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CaregiverResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(caregiverService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CaregiverResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CaregiverUpdateRequest request) {
        return ResponseEntity.ok(caregiverService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CaregiverResponse> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody CaregiverStatusRequest request) {
        return ResponseEntity.ok(caregiverService.changeStatus(id, request));
    }
}
