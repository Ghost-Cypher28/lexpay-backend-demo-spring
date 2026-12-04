package com.lexpay.api.dto;

import com.lexpay.api.entity.enums.EntityStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class LawFirmDtos {

    private LawFirmDtos() {
    }

    public record LawFirmResponse(
            Long id,
            String name,
            String email,
            String phone,
            String address,
            String city,
            String zip,
            EntityStatus status,
            long userCount,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record LawFirmRequest(
            @NotBlank @Size(max = 255) String name,
            @Email String email,
            String phone,
            String address,
            String city,
            String zip,
            @NotNull EntityStatus status
    ) {
    }
}
