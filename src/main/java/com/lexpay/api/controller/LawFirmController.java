package com.lexpay.api.controller;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.entity.enums.EntityStatus;
import com.lexpay.api.dto.LawFirmDtos.LawFirmRequest;
import com.lexpay.api.dto.LawFirmDtos.LawFirmResponse;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.service.LawFirmService;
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

@RestController
@RequestMapping("/api/law-firms")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class LawFirmController {

    private final LawFirmService lawFirmService;

    public LawFirmController(LawFirmService lawFirmService) {
        this.lawFirmService = lawFirmService;
    }

    @GetMapping
    public PageResponse<LawFirmResponse> list(
             @RequestParam(required = false) String search,
             @RequestParam(required = false) EntityStatus status,
             @RequestParam(defaultValue = "1") int page,
             @RequestParam(defaultValue = "10") int size) {
        return lawFirmService.list(search, status, page, size);
    }

    @GetMapping("/{id}")
    public LawFirmResponse get(@PathVariable Long id) {
        return lawFirmService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LawFirmResponse create(@Valid @RequestBody LawFirmRequest request) {
        return lawFirmService.create(request);
    }

    @PutMapping("/{id}")
    public LawFirmResponse update(@PathVariable Long id, @Valid @RequestBody LawFirmRequest request) {
        return lawFirmService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        lawFirmService.delete(id);
        return new MessageResponse("Law firm deleted. Users and lawyers have been unassigned.");
    }
}
