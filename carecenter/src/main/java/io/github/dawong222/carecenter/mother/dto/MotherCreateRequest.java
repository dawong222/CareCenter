package io.github.dawong222.carecenter.mother.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record MotherCreateRequest(
        @NotBlank(message = "이름은 필수입니다") String name,
        @NotBlank(message = "전화번호는 필수입니다") String phone,
        String address,
        @NotNull(message = "생년월일은 필수입니다") LocalDate birthDate
) {}
