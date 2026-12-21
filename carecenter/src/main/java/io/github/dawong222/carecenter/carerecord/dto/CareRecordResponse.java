package io.github.dawong222.carecenter.carerecord.dto;

import io.github.dawong222.carecenter.carerecord.domain.CareRecord;
import io.github.dawong222.carecenter.carerecord.domain.CareRecordType;
import io.github.dawong222.carecenter.carerecord.domain.DiaperType;

import java.time.LocalDateTime;

public record CareRecordResponse(
        Long id,
        Long assignmentId,
        CareRecordType recordType,
        LocalDateTime recordedAt,
        Integer amountMl,
        DiaperType diaperType,
        String memo,
        LocalDateTime createdAt
) {
    public static CareRecordResponse from(CareRecord c) {
        return new CareRecordResponse(
                c.getId(),
                c.getAssignment().getId(),
                c.getRecordType(),
                c.getRecordedAt(),
                c.getAmountMl(),
                c.getDiaperType(),
                c.getMemo(),
                c.getCreatedAt()
        );
    }
}
