package com.lexpay.api.controller;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.dto.TransactionDtos.TransactionBillOption;
import com.lexpay.api.dto.TransactionDtos.TransactionRequest;
import com.lexpay.api.dto.TransactionDtos.TransactionResponse;
import com.lexpay.api.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Transactions", description = "Payments recorded against bills; bill status is recalculated automatically")
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Operation(summary = "List transactions")
    @GetMapping
    public PageResponse<TransactionResponse> list(
            @Parameter(description = "Matches case number, case title or transaction reference")
            @RequestParam(required = false) String search,
            @Parameter(description = "1-based page number") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "10") int size) {
        return transactionService.list(search, page, size);
    }

    @Operation(summary = "Get a transaction")
    @GetMapping("/{id}")
    public TransactionResponse get(@PathVariable Long id) {
        return transactionService.get(id);
    }

    @Operation(summary = "Record a payment",
            description = "A transaction reference is generated when omitted. The bill moves to PARTIAL or PAID as needed.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(@Valid @RequestBody TransactionRequest request) {
        return transactionService.create(request);
    }

    @Operation(summary = "Update a transaction", description = "Recalculates the previous and new bill statuses.")
    @PutMapping("/{id}")
    public TransactionResponse update(@PathVariable Long id, @Valid @RequestBody TransactionRequest request) {
        return transactionService.update(id, request);
    }

    @Operation(summary = "Delete a transaction", description = "Recalculates the affected bill status afterwards.")
    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        transactionService.delete(id);
        return new MessageResponse("Transaction deleted successfully.");
    }

    @Operation(summary = "List unpaid bills available for payment",
            description = "Includes the total, amount already paid and remaining balance.")
    @GetMapping("/bill-options")
    public List<TransactionBillOption> billOptions() {
        return transactionService.billOptions();
    }
}
