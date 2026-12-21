package io.github.dawong222.carecenter.assignment.domain;

import io.github.dawong222.carecenter.caregiver.domain.Caregiver;
import io.github.dawong222.carecenter.mother.domain.Mother;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "assignments")
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Assignment {

    private static final int MIN_DAYS = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "caregiver_id", nullable = false)
    private Caregiver caregiver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mother_id", nullable = false)
    private Mother mother;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private LocalTime defaultStartTime;

    @Column(nullable = false)
    private LocalTime defaultEndTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AssignmentStatus status;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    private Assignment(Caregiver caregiver, Mother mother, LocalDate startDate, LocalDate endDate,
                       LocalTime defaultStartTime, LocalTime defaultEndTime) {
        validatePeriod(startDate, endDate);
        this.caregiver = caregiver;
        this.mother = mother;
        this.startDate = startDate;
        this.endDate = endDate;
        this.defaultStartTime = defaultStartTime;
        this.defaultEndTime = defaultEndTime;
        this.status = AssignmentStatus.ACTIVE;
    }

    // 시작일과 종료일 포함 달력 일수가 5일 이상이어야 한다
    private static void validatePeriod(LocalDate startDate, LocalDate endDate) {
        long days = endDate.toEpochDay() - startDate.toEpochDay() + 1;
        if (days < MIN_DAYS) {
            throw new IllegalArgumentException(
                    "배정 기간은 최소 " + MIN_DAYS + "일이어야 합니다. 요청 기간: " + days + "일");
        }
    }

    public void cancel() {
        this.status = AssignmentStatus.CANCELLED;
    }

    public boolean isActive() {
        return this.status == AssignmentStatus.ACTIVE;
    }
}
