package com.lexpay.api.dto;

import java.math.BigDecimal;
import java.util.List;

public final class TaskScaleDtos {

    private TaskScaleDtos() {
    }

    public record SubTaskResponse(
            Long id,
            String code,
            String description,
            BigDecimal defaultHourlyRate,
            Integer sortOrder
    ) {
    }

    public record TaskScaleResponse(
            Long id,
            String code,
            String name,
            Integer sortOrder,
            List<SubTaskResponse> subTasks
    ) {
    }
}
