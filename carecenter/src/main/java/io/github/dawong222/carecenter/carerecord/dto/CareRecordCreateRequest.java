package io.github.dawong222.carecenter.carerecord.dto;

import io.github.dawong222.carecenter.carerecord.domain.CareRecordType;
import io.github.dawong222.carecenter.carerecord.domain.DiaperType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CareRecordCreateRequest(
        @NotNull(message = "기록 종류는 필수입니다") CareRecordType recordType,
        @NotNull(message = "기록 시각은 필수입니다") LocalDateTime recordedAt,
        Integer amountMl,
        DiaperType diaperType,
        String memo
) {}
