package io.github.dawong222.carecenter.caregiver.dto;

import jakarta.validation.constraints.NotBlank;

public record CaregiverUpdateRequest(
        @NotBlank(message = "이름은 필수입니다") String name,
        @NotBlank(message = "전화번호는 필수입니다") String phone,
        String address
) {}
