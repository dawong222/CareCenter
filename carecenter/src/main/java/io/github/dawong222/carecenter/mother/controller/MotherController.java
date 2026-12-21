package io.github.dawong222.carecenter.mother.controller;

import io.github.dawong222.carecenter.mother.dto.MotherCreateRequest;
import io.github.dawong222.carecenter.mother.dto.MotherResponse;
import io.github.dawong222.carecenter.mother.service.MotherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mothers")
@RequiredArgsConstructor
public class MotherController {

    private final MotherService motherService;

    @PostMapping
    public ResponseEntity<MotherResponse> create(@Valid @RequestBody MotherCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(motherService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<MotherResponse>> findAll() {
        return ResponseEntity.ok(motherService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MotherResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(motherService.findById(id));
    }
}
