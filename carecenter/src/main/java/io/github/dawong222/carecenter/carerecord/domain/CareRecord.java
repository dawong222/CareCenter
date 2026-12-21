package io.github.dawong222.carecenter.carerecord.domain;

import io.github.dawong222.carecenter.assignment.domain.Assignment;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "care_records")
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class CareRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CareRecordType recordType;

    @Column(nullable = false)
    private LocalDateTime recordedAt;

    private Integer amountMl;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private DiaperType diaperType;

    @Column(length = 500)
    private String memo;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Builder
    private CareRecord(Assignment assignment, CareRecordType recordType, LocalDateTime recordedAt,
                       Integer amountMl, DiaperType diaperType, String memo) {
        this.assignment = assignment;
        this.recordType = recordType;
        this.recordedAt = recordedAt;
        this.amountMl = amountMl;
        this.diaperType = diaperType;
        this.memo = memo;
    }
}
