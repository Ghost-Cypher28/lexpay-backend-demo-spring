package com.lexpay.api.dto;

import com.lexpay.api.entity.enums.BillStatus;
import com.lexpay.api.entity.enums.PaymentMethod;
import com.lexpay.api.entity.enums.TransactionStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public final class TransactionDtos {

    private TransactionDtos() {
    }

    public record TransactionRequest(
            @NotNull Long billId,
            @NotNull @DecimalMin("0.01") BigDecimal amountPaid,
            @NotNull LocalDate paymentDate,
            @NotNull PaymentMethod paymentMethod,
            String notes,
            String transactionRef,
            TransactionStatus status
    ) {
    }

    public record TransactionResponse(
            Long id,
            String uuid,
            String transactionRef,
            Long billId,
            String caseNumber,
            String caseTitle,
            BigDecimal amountPaid,
            LocalDate paymentDate,
            PaymentMethod paymentMethod,
            String notes,
            TransactionStatus status,
            Long lawFirmId,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record TransactionBillOption(
            Long id,
            String caseNumber,
            String caseTitle,
            BigDecimal total,
            BigDecimal totalPaid,
            BigDecimal remaining,
            BillStatus status
    ) {
    }
}
