package io.github.dawong222.carecenter.mother.dto;

import io.github.dawong222.carecenter.mother.domain.Mother;

import java.time.LocalDate;

public record MotherResponse(
        Long id,
        String name,
        String phone,
        String address,
        LocalDate birthDate
) {
    public static MotherResponse from(Mother mother) {
        return new MotherResponse(
                mother.getId(),
                mother.getName(),
                mother.getPhone(),
                mother.getAddress(),
                mother.getBirthDate()
        );
    }
}
