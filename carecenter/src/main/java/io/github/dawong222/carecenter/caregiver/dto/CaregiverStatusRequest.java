package io.github.dawong222.carecenter.caregiver.dto;

import io.github.dawong222.carecenter.caregiver.domain.CaregiverStatus;
import jakarta.validation.constraints.NotNull;

public record CaregiverStatusRequest(
        @NotNull(message = "상태는 필수입니다") CaregiverStatus status
) {}
