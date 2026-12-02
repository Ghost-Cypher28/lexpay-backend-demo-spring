package com.lexpay.api.controller;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.domain.enums.EntityStatus;
import com.lexpay.api.dto.LawFirmDtos.LawFirmRequest;
import com.lexpay.api.dto.LawFirmDtos.LawFirmResponse;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.service.LawFirmService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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

@Tag(name = "Law firms", description = "Law firm administration (super admin only)")
@RestController
@RequestMapping("/api/law-firms")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class LawFirmController {

    private final LawFirmService lawFirmService;

    public LawFirmController(LawFirmService lawFirmService) {
        this.lawFirmService = lawFirmService;
    }

    @Operation(summary = "List law firms")
    @GetMapping
    public PageResponse<LawFirmResponse> list(
            @Parameter(description = "Matches name or email") @RequestParam(required = false) String search,
            @Parameter(description = "Status filter") @RequestParam(required = false) EntityStatus status,
            @Parameter(description = "1-based page number") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "10") int size) {
        return lawFirmService.list(search, status, page, size);
    }

    @Operation(summary = "Get a law firm")
    @GetMapping("/{id}")
    public LawFirmResponse get(@PathVariable Long id) {
        return lawFirmService.get(id);
    }

    @Operation(summary = "Create a law firm")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LawFirmResponse create(@Valid @RequestBody LawFirmRequest request) {
        return lawFirmService.create(request);
    }

    @Operation(summary = "Update a law firm")
    @PutMapping("/{id}")
    public LawFirmResponse update(@PathVariable Long id, @Valid @RequestBody LawFirmRequest request) {
        return lawFirmService.update(id, request);
    }

    @Operation(summary = "Delete a law firm",
            description = "Deletes the firm's bills, tasks, transactions and calendar events; users and lawyers are unassigned.")
    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        lawFirmService.delete(id);
        return new MessageResponse("Law firm deleted. Users and lawyers have been unassigned.");
    }
}
