package com.lexpay.api.controller;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.domain.enums.EntityStatus;
import com.lexpay.api.dto.LawyerDtos.LawyerRequest;
import com.lexpay.api.dto.LawyerDtos.LawyerResponse;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.service.LawyerService;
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

@Tag(name = "Lawyers", description = "Lawyer directory, scoped to the caller's law firm")
@RestController
@RequestMapping("/api/lawyers")
public class LawyerController {

    private final LawyerService lawyerService;

    public LawyerController(LawyerService lawyerService) {
        this.lawyerService = lawyerService;
    }

    @Operation(summary = "List lawyers")
    @GetMapping
    public PageResponse<LawyerResponse> list(
            @Parameter(description = "Matches name, email or phone") @RequestParam(required = false) String search,
            @Parameter(description = "Specialization filter") @RequestParam(required = false) String specialization,
            @Parameter(description = "Status filter") @RequestParam(required = false) EntityStatus status,
            @Parameter(description = "1-based page number") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "10") int size) {
        return lawyerService.list(search, specialization, status, page, size);
    }

    @Operation(summary = "Get a lawyer")
    @GetMapping("/{id}")
    public LawyerResponse get(@PathVariable Long id) {
        return lawyerService.get(id);
    }

    @Operation(summary = "Create a lawyer", description = "Super admins must supply lawFirmId.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LawyerResponse create(@Valid @RequestBody LawyerRequest request) {
        return lawyerService.create(request);
    }

    @Operation(summary = "Update a lawyer")
    @PutMapping("/{id}")
    public LawyerResponse update(@PathVariable Long id, @Valid @RequestBody LawyerRequest request) {
        return lawyerService.update(id, request);
    }

    @Operation(summary = "Delete a lawyer")
    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        lawyerService.delete(id);
        return new MessageResponse("Lawyer deleted successfully.");
    }
}
