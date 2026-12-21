package io.github.dawong222.carecenter.carerecord.repository;

import io.github.dawong222.carecenter.carerecord.domain.CareRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CareRecordRepository extends JpaRepository<CareRecord, Long> {

    List<CareRecord> findByAssignmentIdAndRecordedAtBetweenOrderByRecordedAt(
            Long assignmentId, LocalDateTime start, LocalDateTime end);
}
