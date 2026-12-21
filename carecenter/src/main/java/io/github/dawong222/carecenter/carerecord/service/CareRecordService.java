package io.github.dawong222.carecenter.carerecord.service;

import io.github.dawong222.carecenter.assignment.domain.Assignment;
import io.github.dawong222.carecenter.assignment.repository.AssignmentRepository;
import io.github.dawong222.carecenter.carerecord.domain.CareRecord;
import io.github.dawong222.carecenter.carerecord.domain.CareRecordType;
import io.github.dawong222.carecenter.carerecord.domain.DiaperType;
import io.github.dawong222.carecenter.carerecord.dto.CareRecordCreateRequest;
import io.github.dawong222.carecenter.carerecord.dto.CareRecordResponse;
import io.github.dawong222.carecenter.carerecord.dto.DailySummaryResponse;
import io.github.dawong222.carecenter.carerecord.repository.CareRecordRepository;
import io.github.dawong222.carecenter.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CareRecordService {

    private final CareRecordRepository careRecordRepository;
    private final AssignmentRepository assignmentRepository;

    @Transactional
    public CareRecordResponse create(Long assignmentId, CareRecordCreateRequest request) {
        Assignment assignment = findAssignment(assignmentId);

        if (!assignment.isActive()) {
            throw new IllegalArgumentException("취소된 배정에는 기록할 수 없습니다.");
        }

        LocalDate recordDate = request.recordedAt().toLocalDate();
        if (recordDate.isBefore(assignment.getStartDate()) || recordDate.isAfter(assignment.getEndDate())) {
            throw new IllegalArgumentException("기록 날짜는 배정 기간 안이어야 합니다.");
        }

        if (request.recordType() == CareRecordType.FEEDING && request.diaperType() != null) {
            throw new IllegalArgumentException("수유 기록에 배변 종류를 입력할 수 없습니다.");
        }
        if (request.recordType() == CareRecordType.DIAPER) {
            if (request.amountMl() != null) {
                throw new IllegalArgumentException("배변 기록에 수유량을 입력할 수 없습니다.");
            }
            if (request.diaperType() == null) {
                throw new IllegalArgumentException("배변 기록에는 배변 종류가 필수입니다.");
            }
        }

        CareRecord record = CareRecord.builder()
                .assignment(assignment)
                .recordType(request.recordType())
                .recordedAt(request.recordedAt())
                .amountMl(request.amountMl())
                .diaperType(request.diaperType())
                .memo(request.memo())
                .build();

        return CareRecordResponse.from(careRecordRepository.save(record));
    }

    public List<CareRecordResponse> findByDate(Long assignmentId, LocalDate date) {
        findAssignment(assignmentId);
        return careRecordRepository.findByAssignmentIdAndRecordedAtBetweenOrderByRecordedAt(
                        assignmentId, date.atStartOfDay(), date.plusDays(1).atStartOfDay())
                .stream().map(CareRecordResponse::from).toList();
    }

    public DailySummaryResponse getSummary(Long assignmentId, LocalDate date) {
        findAssignment(assignmentId);
        List<CareRecord> records = careRecordRepository.findByAssignmentIdAndRecordedAtBetweenOrderByRecordedAt(
                assignmentId, date.atStartOfDay(), date.plusDays(1).atStartOfDay());

        long feedingCount = records.stream().filter(r -> r.getRecordType() == CareRecordType.FEEDING).count();
        int totalAmountMl = records.stream()
                .filter(r -> r.getRecordType() == CareRecordType.FEEDING && r.getAmountMl() != null)
                .mapToInt(CareRecord::getAmountMl).sum();
        long urineCount = records.stream().filter(r -> r.getDiaperType() == DiaperType.URINE).count();
        long stoolCount = records.stream().filter(r -> r.getDiaperType() == DiaperType.STOOL).count();

        return new DailySummaryResponse(feedingCount, totalAmountMl, urineCount, stoolCount);
    }

    private Assignment findAssignment(Long assignmentId) {
        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("배정을 찾을 수 없습니다. id=" + assignmentId));
    }
}
