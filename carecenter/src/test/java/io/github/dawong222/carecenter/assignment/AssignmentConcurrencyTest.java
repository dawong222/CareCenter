package io.github.dawong222.carecenter.assignment;

import io.github.dawong222.carecenter.assignment.dto.AssignmentCreateRequest;
import io.github.dawong222.carecenter.assignment.repository.AssignmentRepository;
import io.github.dawong222.carecenter.assignment.service.AssignmentService;
import io.github.dawong222.carecenter.carerecord.repository.CareRecordRepository;
import io.github.dawong222.carecenter.caregiver.domain.Caregiver;
import io.github.dawong222.carecenter.caregiver.repository.CaregiverRepository;
import io.github.dawong222.carecenter.mother.domain.Mother;
import io.github.dawong222.carecenter.mother.repository.MotherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AssignmentConcurrencyTest {

    @Autowired AssignmentService assignmentService;
    @Autowired AssignmentRepository assignmentRepository;
    @Autowired CareRecordRepository careRecordRepository;
    @Autowired CaregiverRepository caregiverRepository;
    @Autowired MotherRepository motherRepository;

    private Long caregiverId;
    private Long motherId;

    @BeforeEach
    void setUp() {
        careRecordRepository.deleteAll();
        assignmentRepository.deleteAll();
        motherRepository.deleteAll();
        caregiverRepository.deleteAll();

        Caregiver caregiver = caregiverRepository.save(Caregiver.builder()
                .name("김관리")
                .phone("010-1111-1111")
                .hireDate(LocalDate.of(2024, 1, 1))
                .build());
        Mother mother = motherRepository.save(Mother.builder()
                .name("이산모")
                .phone("010-2222-2222")
                .birthDate(LocalDate.of(1990, 5, 1))
                .build());
        caregiverId = caregiver.getId();
        motherId = mother.getId();
    }

    @Test
    @DisplayName("같은 관리사에게 겹치는 기간을 동시에 요청하면 정확히 1건만 성공한다")
    void concurrentAssignmentOnlyOneSucceeds() throws InterruptedException {
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);

        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger failCount = new AtomicInteger();

        for (int i = 0; i < threadCount; i++) {
            final int motherOffset = i; // 산모는 같은 사람이므로 offset 무시 (관리사 중복 테스트)
            executor.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    assignmentService.create(new AssignmentCreateRequest(
                            caregiverId,
                            motherId,
                            LocalDate.of(2025, 3, 1),
                            LocalDate.of(2025, 3, 10),
                            LocalTime.of(9, 0),
                            LocalTime.of(18, 0)
                    ));
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failCount.incrementAndGet();
                }
            });
        }

        ready.await();
        start.countDown();
        executor.shutdown();
        executor.awaitTermination(10, java.util.concurrent.TimeUnit.SECONDS);

        assertThat(successCount.get()).isEqualTo(1);
        assertThat(failCount.get()).isEqualTo(threadCount - 1);
        assertThat(assignmentRepository.count()).isEqualTo(1);
    }
}
