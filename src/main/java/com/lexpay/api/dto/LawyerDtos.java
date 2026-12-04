package com.lexpay.api.dto;

import com.lexpay.api.entity.enums.EntityStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public final class LawyerDtos {

    private LawyerDtos() {
    }

    public record LawyerResponse(
            Long id,
            String name,
            String experienceLevel,
            String email,
            String address,
            String phone,
            List<String> specialization,
            EntityStatus status,
            Long lawFirmId,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record LawyerRequest(
            @NotBlank String name,
            @NotBlank String experienceLevel,
            @NotBlank @Email String email,
            String address,
            @NotBlank String phone,
            @NotEmpty List<String> specialization,
            @NotNull EntityStatus status,
            Long lawFirmId
    ) {
    }
}
