package io.github.dawong222.carecenter.assignment.dto;

import io.github.dawong222.carecenter.assignment.domain.Assignment;
import io.github.dawong222.carecenter.assignment.domain.AssignmentStatus;

import java.time.LocalDate;
import java.time.LocalTime;

public record AssignmentResponse(
        Long id,
        Long caregiverId,
        String caregiverName,
        Long motherId,
        String motherName,
        LocalDate startDate,
        LocalDate endDate,
        LocalTime defaultStartTime,
        LocalTime defaultEndTime,
        AssignmentStatus status
) {
    public static AssignmentResponse from(Assignment assignment) {
        return new AssignmentResponse(
                assignment.getId(),
                assignment.getCaregiver().getId(),
                assignment.getCaregiver().getName(),
                assignment.getMother().getId(),
                assignment.getMother().getName(),
                assignment.getStartDate(),
                assignment.getEndDate(),
                assignment.getDefaultStartTime(),
                assignment.getDefaultEndTime(),
                assignment.getStatus()
        );
    }
}
