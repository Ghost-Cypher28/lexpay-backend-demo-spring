package com.lexpay.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public final class CalendarDtos {

    private CalendarDtos() {
    }

    public record EventRequest(
            @NotBlank String eventTitle,
            String eventColor,
            @NotNull LocalDateTime startDate,
            @NotNull LocalDateTime endDate,
            String description,
            Long billId,
            String caseNumber,
            Long lawFirmId
    ) {
    }

    public record EventResponse(
            Long id,
            String title,
            LocalDateTime start,
            LocalDateTime end,
            String color,
            String description,
            String caseNumber,
            Long billId,
            Long lawFirmId,
            String lawFirmName
    ) {
    }
}
