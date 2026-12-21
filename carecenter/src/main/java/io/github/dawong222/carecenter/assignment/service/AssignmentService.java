package io.github.dawong222.carecenter.assignment.service;

import io.github.dawong222.carecenter.assignment.domain.Assignment;
import io.github.dawong222.carecenter.assignment.dto.AssignmentCreateRequest;
import io.github.dawong222.carecenter.assignment.dto.AssignmentResponse;
import io.github.dawong222.carecenter.assignment.repository.AssignmentRepository;
import io.github.dawong222.carecenter.caregiver.domain.Caregiver;
import io.github.dawong222.carecenter.caregiver.service.CaregiverService;
import io.github.dawong222.carecenter.global.exception.ConflictException;
import io.github.dawong222.carecenter.global.exception.NotFoundException;
import io.github.dawong222.carecenter.mother.domain.Mother;
import io.github.dawong222.carecenter.mother.service.MotherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final CaregiverService caregiverService;
    private final MotherService motherService;

    @Transactional
    public AssignmentResponse create(AssignmentCreateRequest request) {
        if (!request.defaultEndTime().isAfter(request.defaultStartTime())) {
            throw new IllegalArgumentException("퇴근 시각은 출근 시각보다 늦어야 합니다.");
        }
        Caregiver caregiver = caregiverService.findCaregiverById(request.caregiverId());
        Mother mother = motherService.findMotherById(request.motherId());

        // 애플리케이션 레벨 중복 검사: 친절한 메시지 제공
        checkOverlap(request.caregiverId(), request.motherId(), request.startDate(), request.endDate());

        Assignment assignment = Assignment.builder()
                .caregiver(caregiver)
                .mother(mother)
                .startDate(request.startDate())
                .endDate(request.endDate())
                .defaultStartTime(request.defaultStartTime())
                .defaultEndTime(request.defaultEndTime())
                .build();

        try {
            return AssignmentResponse.from(assignmentRepository.saveAndFlush(assignment));
        } catch (Exception e) {
            // DB 배제 제약 위반: 동시 요청으로 애플리케이션 검사를 통과했더라도 DB가 최종 차단
            if (e.getMessage() != null && e.getMessage().contains("exclusion constraint")) {
                throw new ConflictException("배정 기간이 겹칩니다. 다른 기간을 선택해주세요.");
            }
            throw e;
        }
    }

    public List<AssignmentResponse> findAll() {
        return assignmentRepository.findAllByOrderByStartDateDesc().stream()
                .map(AssignmentResponse::from)
                .toList();
    }

    public AssignmentResponse findById(Long id) {
        return AssignmentResponse.from(findAssignmentById(id));
    }

    @Transactional
    public AssignmentResponse cancel(Long id) {
        Assignment assignment = findAssignmentById(id);
        assignment.cancel();
        return AssignmentResponse.from(assignment);
    }

    // 일정 보드: 기간에 걸친 모든 ACTIVE 배정을 한 번의 쿼리로 조회
    public List<AssignmentResponse> findScheduleBoard(LocalDate startDate, LocalDate endDate) {
        return assignmentRepository.findScheduleBoard(startDate, endDate).stream()
                .map(AssignmentResponse::from)
                .toList();
    }

    private void checkOverlap(Long caregiverId, Long motherId, LocalDate startDate, LocalDate endDate) {
        if (assignmentRepository.existsOverlapForCaregiver(caregiverId, startDate, endDate)) {
            throw new ConflictException("해당 관리사는 요청 기간에 이미 배정이 있습니다.");
        }
        if (assignmentRepository.existsOverlapForMother(motherId, startDate, endDate)) {
            throw new ConflictException("해당 산모는 요청 기간에 이미 배정이 있습니다.");
        }
    }

    private Assignment findAssignmentById(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("배정을 찾을 수 없습니다. id=" + id));
    }
}
