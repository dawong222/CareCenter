package io.github.dawong222.carecenter.caregiver.service;

import io.github.dawong222.carecenter.caregiver.domain.Caregiver;
import io.github.dawong222.carecenter.caregiver.dto.*;
import io.github.dawong222.carecenter.caregiver.repository.CaregiverRepository;
import io.github.dawong222.carecenter.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CaregiverService {

    private final CaregiverRepository caregiverRepository;

    @Transactional
    public CaregiverResponse create(CaregiverCreateRequest request) {
        Caregiver caregiver = Caregiver.builder()
                .name(request.name())
                .phone(request.phone())
                .address(request.address())
                .hireDate(request.hireDate())
                .build();
        return CaregiverResponse.from(caregiverRepository.save(caregiver));
    }

    public List<CaregiverResponse> findAll() {
        return caregiverRepository.findAll().stream()
                .map(CaregiverResponse::from)
                .toList();
    }

    public CaregiverResponse findById(Long id) {
        return CaregiverResponse.from(findCaregiverById(id));
    }

    @Transactional
    public CaregiverResponse update(Long id, CaregiverUpdateRequest request) {
        Caregiver caregiver = findCaregiverById(id);
        caregiver.update(request.name(), request.phone(), request.address());
        return CaregiverResponse.from(caregiver);
    }

    @Transactional
    public CaregiverResponse changeStatus(Long id, CaregiverStatusRequest request) {
        Caregiver caregiver = findCaregiverById(id);
        switch (request.status()) {
            case ACTIVE -> caregiver.activate();
            case INACTIVE -> caregiver.deactivate();
        }
        return CaregiverResponse.from(caregiver);
    }

    public Caregiver findCaregiverById(Long id) {
        return caregiverRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("관리사를 찾을 수 없습니다. id=" + id));
    }
}
