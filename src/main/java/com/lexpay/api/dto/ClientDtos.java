package com.lexpay.api.dto;

import com.lexpay.api.entity.enums.EntityStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public final class ClientDtos {

    private ClientDtos() {
    }

    public record ClientResponse(
            Long id,
            String clientCode,
            String clientName,
            String email,
            String phoneNumber,
            String address,
            EntityStatus status,
            Long lawFirmId,
            String lawFirmName,
            Summaries.ClientTypeSummary clientType,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record ClientDetailResponse(
            ClientResponse client,
            List<BillDtos.BillSummary> recentBills
    ) {
    }

    public record ClientRequest(
            @NotBlank String clientName,
            @NotBlank @Email String email,
            @NotBlank String phoneNumber,
            @NotBlank String address,
            @NotNull Long clientTypeId,
            @NotNull EntityStatus status,
            Long lawFirmId
    ) {
    }
}
