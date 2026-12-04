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

@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    @GetMapping
    public PageResponse<BillResponse> list(
             @RequestParam(required = false) String search,
             @RequestParam(required = false) String status,
             @RequestParam(defaultValue = "1") int page,
             @RequestParam(defaultValue = "10") int size) {
        return billService.list(search, status, page, size);
    }

    @GetMapping("/{id}")
    public BillResponse get(@PathVariable Long id) {
        return billService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BillResponse create(@Valid @RequestBody CreateBillRequest request) {
        return billService.create(request);
    }

    @PutMapping("/{id}")
    public BillResponse update(@PathVariable Long id, @Valid @RequestBody UpdateBillRequest request) {
        return billService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        billService.delete(id);
        return new MessageResponse("Bill deleted successfully.");
    }

    @PatchMapping("/{id}/mark-paid")
    public BillResponse markAsPaid(@PathVariable Long id) {
        return billService.markAsPaid(id);
    }

    @PatchMapping("/{id}/send")
    public BillResponse sendToClient(@PathVariable Long id) {
        return billService.sendToClient(id);
    }

    @PostMapping("/export")
    public List<BillResponse> export(@RequestBody(required = false) ExportRequest request) {
        return billService.export(request);
    }

    @GetMapping("/next-case-number")
    public NextCaseNumberResponse nextCaseNumber(
             @RequestParam(required = false) Long lawFirmId) {
        return billService.nextCaseNumber(lawFirmId);
    }

    @PostMapping("/preview")
    public PreviewResponse preview(@Valid @RequestBody PreviewRequest request) {
        return billService.preview(request);
    }
}
