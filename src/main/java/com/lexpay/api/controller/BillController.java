package com.lexpay.api.controller;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.dto.BillDtos.BillResponse;
import com.lexpay.api.dto.BillDtos.CreateBillRequest;
import com.lexpay.api.dto.BillDtos.ExportRequest;
import com.lexpay.api.dto.BillDtos.NextCaseNumberResponse;
import com.lexpay.api.dto.BillDtos.PreviewRequest;
import com.lexpay.api.dto.BillDtos.PreviewResponse;
import com.lexpay.api.dto.BillDtos.UpdateBillRequest;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.service.BillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Bills", description = "Bill creation, task-based pricing with VAT, previews and exports")
@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    @Operation(summary = "List bills",
            description = "Firm-scoped, paginated list. Status accepts DRAFT, PENDING, SENT, PARTIAL, PAID, OVERDUE.")
    @GetMapping
    public PageResponse<BillResponse> list(
            @Parameter(description = "Matches case number, title or client name") @RequestParam(required = false) String search,
            @Parameter(description = "Bill status filter") @RequestParam(required = false) String status,
            @Parameter(description = "1-based page number") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "10") int size) {
        return billService.list(search, status, page, size);
    }

    @Operation(summary = "Get a bill with its tasks")
    @GetMapping("/{id}")
    public BillResponse get(@PathVariable Long id) {
        return billService.get(id);
    }

    @Operation(summary = "Create a bill",
            description = "Tasks are recomputed server-side: VAT at 16% and fixed fees for communications sub-tasks. "
                    + "The case number is generated when omitted.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BillResponse create(@Valid @RequestBody CreateBillRequest request) {
        return billService.create(request);
    }

    @Operation(summary = "Update a bill", description = "Replaces the bill's tasks with the supplied list and recalculates totals.")
    @PutMapping("/{id}")
    public BillResponse update(@PathVariable Long id, @Valid @RequestBody UpdateBillRequest request) {
        return billService.update(id, request);
    }

    @Operation(summary = "Delete a bill", description = "Also removes its transactions and tasks, and detaches calendar events.")
    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        billService.delete(id);
        return new MessageResponse("Bill deleted successfully.");
    }

    @Operation(summary = "Mark a bill as paid")
    @PatchMapping("/{id}/mark-paid")
    public BillResponse markAsPaid(@PathVariable Long id) {
        return billService.markAsPaid(id);
    }

    @Operation(summary = "Mark a bill as sent to the client")
    @PatchMapping("/{id}/send")
    public BillResponse sendToClient(@PathVariable Long id) {
        return billService.sendToClient(id);
    }

    @Operation(summary = "Export bills",
            description = "With no ids, exports every bill in scope; otherwise exports the requested ids.")
    @PostMapping("/export")
    public List<BillResponse> export(@RequestBody(required = false) ExportRequest request) {
        return billService.export(request);
    }

    @Operation(summary = "Preview the next case number", description = "Format {year}/HP/{0000} per law firm.")
    @GetMapping("/next-case-number")
    public NextCaseNumberResponse nextCaseNumber(
            @Parameter(description = "Required for super admins") @RequestParam(required = false) Long lawFirmId) {
        return billService.nextCaseNumber(lawFirmId);
    }

    @Operation(summary = "Preview a bill", description = "Calculates totals for the supplied tasks without persisting anything.")
    @PostMapping("/preview")
    public PreviewResponse preview(@Valid @RequestBody PreviewRequest request) {
        return billService.preview(request);
    }
}
