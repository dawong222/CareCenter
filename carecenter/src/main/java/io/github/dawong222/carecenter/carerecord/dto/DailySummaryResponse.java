package io.github.dawong222.carecenter.carerecord.dto;

public record DailySummaryResponse(
        long feedingCount,
        int totalAmountMl,
        long urineCount,
        long stoolCount
) {}
