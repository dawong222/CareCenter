package io.github.dawong222.carecenter.carerecord.repository;

import io.github.dawong222.carecenter.carerecord.domain.CareRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface CareRecordRepository extends JpaRepository<CareRecord, Long> {

    // Between은 양 끝을 포함하므로 자정(00:00) 기록이 전날 집계에도 포함되는 문제가 있음
    // >= start AND < end 로 반열린 구간을 사용해 자정 기록을 다음 날에만 귀속
    @Query("""
            SELECT c FROM CareRecord c
            WHERE c.assignment.id = :assignmentId
              AND c.recordedAt >= :start
              AND c.recordedAt < :end
            ORDER BY c.recordedAt
            """)
    List<CareRecord> findByDay(
            @Param("assignmentId") Long assignmentId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}
