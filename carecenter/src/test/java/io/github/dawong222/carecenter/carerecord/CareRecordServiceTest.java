package io.github.dawong222.carecenter.carerecord;

import io.github.dawong222.carecenter.assignment.domain.Assignment;
import io.github.dawong222.carecenter.assignment.repository.AssignmentRepository;
import io.github.dawong222.carecenter.carerecord.domain.CareRecordType;
import io.github.dawong222.carecenter.carerecord.domain.DiaperType;
import io.github.dawong222.carecenter.carerecord.dto.CareRecordCreateRequest;
import io.github.dawong222.carecenter.carerecord.dto.DailySummaryResponse;
import io.github.dawong222.carecenter.carerecord.repository.CareRecordRepository;
import io.github.dawong222.carecenter.carerecord.service.CareRecordService;
import io.github.dawong222.carecenter.caregiver.domain.Caregiver;
import io.github.dawong222.carecenter.caregiver.repository.CaregiverRepository;
import io.github.dawong222.carecenter.mother.domain.Mother;
import io.github.dawong222.carecenter.mother.repository.MotherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class CareRecordServiceTest {

    @Autowired CareRecordService careRecordService;
    @Autowired CareRecordRepository careRecordRepository;
    @Autowired AssignmentRepository assignmentRepository;
    @Autowired CaregiverRepository caregiverRepository;
    @Autowired MotherRepository motherRepository;

    private Long assignmentId;
    private static final LocalDate START = LocalDate.of(2025, 6, 1);
    private static final LocalDate END   = LocalDate.of(2025, 6, 14);

    @BeforeEach
    void setUp() {
        Caregiver caregiver = caregiverRepository.save(Caregiver.builder()
                .name("김관리").phone("010-1111-1111").hireDate(LocalDate.of(2024, 1, 1)).build());
        Mother mother = motherRepository.save(Mother.builder()
                .name("이산모").phone("010-2222-2222").birthDate(LocalDate.of(1990, 5, 1)).build());

        Assignment assignment = Assignment.builder()
                .caregiver(caregiver).mother(mother)
                .startDate(START).endDate(END)
                .defaultStartTime(LocalTime.of(9, 0)).defaultEndTime(LocalTime.of(18, 0))
                .build();
        assignmentId = assignmentRepository.save(assignment).getId();
    }

    @Test
    @DisplayName("하루 요약: 수유 횟수, 총 수유량, 소변·대변 횟수를 올바르게 집계한다")
    void dailySummary_aggregatesCorrectly() {
        LocalDate day = LocalDate.of(2025, 6, 5);

        // 수유 2건 (120ml, 80ml)
        careRecordService.create(assignmentId, new CareRecordCreateRequest(
                CareRecordType.FEEDING, day.atTime(8, 0), 120, null, null));
        careRecordService.create(assignmentId, new CareRecordCreateRequest(
                CareRecordType.FEEDING, day.atTime(11, 0), 80, null, null));
        // 소변 1건
        careRecordService.create(assignmentId, new CareRecordCreateRequest(
                CareRecordType.DIAPER, day.atTime(9, 0), null, DiaperType.URINE, null));
        // 대변 1건
        careRecordService.create(assignmentId, new CareRecordCreateRequest(
                CareRecordType.DIAPER, day.atTime(13, 0), null, DiaperType.STOOL, null));

        DailySummaryResponse summary = careRecordService.getSummary(assignmentId, day);

        assertThat(summary.feedingCount()).isEqualTo(2);
        assertThat(summary.totalAmountMl()).isEqualTo(200);
        assertThat(summary.urineCount()).isEqualTo(1);
        assertThat(summary.stoolCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("배정 기간 밖 날짜로 기록하면 400 예외가 발생한다")
    void create_outsidePeriod_throwsException() {
        LocalDateTime outsideDate = END.plusDays(1).atTime(10, 0);

        assertThatThrownBy(() -> careRecordService.create(assignmentId,
                new CareRecordCreateRequest(CareRecordType.FEEDING, outsideDate, 100, null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("배정 기간 안이어야 합니다");
    }

    @Test
    @DisplayName("수유 기록에 배변 종류를 넣으면 400 예외가 발생한다")
    void create_feedingWithDiaperType_throwsException() {
        assertThatThrownBy(() -> careRecordService.create(assignmentId,
                new CareRecordCreateRequest(CareRecordType.FEEDING, START.atTime(9, 0), 100, DiaperType.URINE, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("수유 기록에 배변 종류를 입력할 수 없습니다");
    }

    @Test
    @DisplayName("다음 날 00:00 기록은 전날 요약에 포함되지 않는다")
    void dailySummary_midnightRecord_belongsToNextDay() {
        LocalDate day = LocalDate.of(2025, 6, 5);

        // 6/5 23:59 기록 → 6/5 요약에 포함
        careRecordService.create(assignmentId, new CareRecordCreateRequest(
                CareRecordType.FEEDING, day.atTime(23, 59), 100, null, null));
        // 6/6 00:00 기록 → 6/5 요약에 포함되면 안 됨
        careRecordService.create(assignmentId, new CareRecordCreateRequest(
                CareRecordType.FEEDING, day.plusDays(1).atStartOfDay(), 50, null, null));

        DailySummaryResponse summary = careRecordService.getSummary(assignmentId, day);

        assertThat(summary.feedingCount()).isEqualTo(1);
        assertThat(summary.totalAmountMl()).isEqualTo(100);
    }

    @Test
    @DisplayName("배변 기록에 배변 종류가 없으면 400 예외가 발생한다")
    void create_diaperWithoutDiaperType_throwsException() {
        assertThatThrownBy(() -> careRecordService.create(assignmentId,
                new CareRecordCreateRequest(CareRecordType.DIAPER, START.atTime(9, 0), null, null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("배변 기록에는 배변 종류가 필수입니다");
    }
}
