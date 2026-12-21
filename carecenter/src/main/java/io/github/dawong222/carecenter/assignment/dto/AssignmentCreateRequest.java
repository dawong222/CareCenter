package io.github.dawong222.carecenter.assignment.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record AssignmentCreateRequest(
        @NotNull(message = "관리사 ID는 필수입니다") Long caregiverId,
        @NotNull(message = "산모 ID는 필수입니다") Long motherId,
        @NotNull(message = "시작일은 필수입니다") LocalDate startDate,
        @NotNull(message = "종료일은 필수입니다") LocalDate endDate,
        @NotNull(message = "기본 출근 시각은 필수입니다") LocalTime defaultStartTime,
        @NotNull(message = "기본 퇴근 시각은 필수입니다") LocalTime defaultEndTime
) {}
