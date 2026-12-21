package io.github.dawong222.carecenter.assignment.repository;

import io.github.dawong222.carecenter.assignment.domain.Assignment;
import io.github.dawong222.carecenter.assignment.domain.AssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    // 관리사 기간 중복 검사: ACTIVE 상태이면서 기간이 겹치는 배정
    @Query("""
            SELECT COUNT(a) > 0 FROM Assignment a
            WHERE a.caregiver.id = :caregiverId
              AND a.status = 'ACTIVE'
              AND a.startDate <= :endDate
              AND a.endDate >= :startDate
            """)
    boolean existsOverlapForCaregiver(
            @Param("caregiverId") Long caregiverId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // 산모 기간 중복 검사
    @Query("""
            SELECT COUNT(a) > 0 FROM Assignment a
            WHERE a.mother.id = :motherId
              AND a.status = 'ACTIVE'
              AND a.startDate <= :endDate
              AND a.endDate >= :startDate
            """)
    boolean existsOverlapForMother(
            @Param("motherId") Long motherId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // 일정 보드: 기간에 걸친 ACTIVE 배정을 관리사·산모 정보와 함께 조회 (N+1 방지)
    @Query("""
            SELECT a FROM Assignment a
            JOIN FETCH a.caregiver
            JOIN FETCH a.mother
            WHERE a.status = 'ACTIVE'
              AND a.startDate <= :endDate
              AND a.endDate >= :startDate
            ORDER BY a.caregiver.id, a.startDate
            """)
    List<Assignment> findScheduleBoard(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    List<Assignment> findAllByOrderByStartDateDesc();
}
