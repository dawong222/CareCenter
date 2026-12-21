package io.github.dawong222.carecenter.caregiver.dto;

import io.github.dawong222.carecenter.caregiver.domain.Caregiver;
import io.github.dawong222.carecenter.caregiver.domain.CaregiverStatus;

import java.time.LocalDate;

public record CaregiverResponse(
        Long id,
        String name,
        String phone,
        String address,
        CaregiverStatus status,
        LocalDate hireDate
) {
    public static CaregiverResponse from(Caregiver caregiver) {
        return new CaregiverResponse(
                caregiver.getId(),
                caregiver.getName(),
                caregiver.getPhone(),
                caregiver.getAddress(),
                caregiver.getStatus(),
                caregiver.getHireDate()
        );
    }
}
