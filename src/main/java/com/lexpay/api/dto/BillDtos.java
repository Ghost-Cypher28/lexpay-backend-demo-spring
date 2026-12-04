package com.lexpay.api.dto;

import com.lexpay.api.entity.enums.BillStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class BillDtos {

    private BillDtos() {
    }

    public record TaskInput(
            @NotNull Long lawyerId,
            @NotNull Long taskScaleId,
            @NotNull Long subTaskId,
            @DecimalMin("0.0") BigDecimal hours,
            @DecimalMin("0.0") BigDecimal hourlyRate,
            @NotNull LocalDate datePerformed,
            String additionalDescription
    ) {
    }

    public record CreateBillRequest(
            @NotNull Long clientId,
            @NotBlank String caseTitle,
            String caseNumber,
            @NotBlank String caseParties,
            BillStatus status,
            Long assignedLawyerId,
            @NotNull LocalDate billDate,
            @NotNull LocalDate dueDate,
            @NotEmpty List<TaskInput> tasks,
            Long lawFirmId
    ) {
    }

    public record UpdateBillRequest(
            @NotNull Long clientId,
            @NotBlank String caseTitle,
            String caseNumber,
            @NotBlank String caseParties,
            @NotNull BillStatus status,
            Long assignedLawyerId,
            @NotNull LocalDate billDate,
            @NotNull LocalDate dueDate,
            @NotEmpty List<TaskInput> tasks
    ) {
    }

    public record TaskResponse(
            Long id,
            String uuid,
            Long lawyerId,
            String lawyerName,
            Long taskScaleId,
            String scaleHead,
            Long subTaskId,
            String subTaskCode,
            String taskName,
            BigDecimal hours,
            BigDecimal hourlyRate,
            BigDecimal amount,
            LocalDate datePerformed,
            String additionalDescription
    ) {
    }

    public record BillResponse(
            Long id,
            String uuid,
            Long lawFirmId,
            String lawFirmName,
            Summaries.ClientSummary client,
            String caseTitle,
            String caseNumber,
            String caseParties,
            BillStatus status,
            boolean overdue,
            Summaries.LawyerSummary assignedLawyer,
            LocalDate billDate,
            LocalDate dueDate,
            BigDecimal subtotal,
            BigDecimal tax,
            BigDecimal total,
            List<TaskResponse> tasks,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record BillSummary(
            Long id,
            String uuid,
            String caseNumber,
            String caseTitle,
            String clientName,
            BillStatus status,
            boolean overdue,
            LocalDate billDate,
            LocalDate dueDate,
            BigDecimal total,
            Instant createdAt
    ) {
    }

    public record PreviewRequest(
            Long clientId,
            String caseTitle,
            String caseNumber,
            String caseParties,
            @NotNull LocalDate billDate,
            @NotNull LocalDate dueDate,
            @NotEmpty List<TaskInput> tasks,
            Long lawFirmId
    ) {
    }

    public record PreviewResponse(
            String caseNumber,
            String caseTitle,
            String caseParties,
            Summaries.ClientSummary client,
            BigDecimal subtotal,
            BigDecimal tax,
            BigDecimal total,
            List<TaskResponse> tasks
    ) {
    }

    public record ExportRequest(
            List<Long> ids
    ) {
    }

    public record NextCaseNumberResponse(
            String caseNumber
    ) {
    }
}
