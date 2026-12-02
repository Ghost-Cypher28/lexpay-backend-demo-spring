package com.lexpay.api.dto;

import jakarta.validation.constraints.NotBlank;

public final class ClientTypeDtos {

    private ClientTypeDtos() {
    }

    public record ClientTypeResponse(
            Long id,
            String name,
            String description,
            long clientCount
    ) {
    }

    public record ClientTypeRequest(
            @NotBlank String name,
            String description
    ) {
    }
}
