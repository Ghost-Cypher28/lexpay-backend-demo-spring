package com.lexpay.api.controller;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.entity.enums.EntityStatus;
import com.lexpay.api.dto.LawyerDtos.LawyerRequest;
import com.lexpay.api.dto.LawyerDtos.LawyerResponse;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.service.LawyerService;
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

@RestController
@RequestMapping("/api/lawyers")
public class LawyerController {

    private final LawyerService lawyerService;

    public LawyerController(LawyerService lawyerService) {
        this.lawyerService = lawyerService;
    }

    @GetMapping
    public PageResponse<LawyerResponse> list(
             @RequestParam(required = false) String search,
             @RequestParam(required = false) String specialization,
             @RequestParam(required = false) EntityStatus status,
             @RequestParam(defaultValue = "1") int page,
             @RequestParam(defaultValue = "10") int size) {
        return lawyerService.list(search, specialization, status, page, size);
    }

    @GetMapping("/{id}")
    public LawyerResponse get(@PathVariable Long id) {
        return lawyerService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LawyerResponse create(@Valid @RequestBody LawyerRequest request) {
        return lawyerService.create(request);
    }

    @PutMapping("/{id}")
    public LawyerResponse update(@PathVariable Long id, @Valid @RequestBody LawyerRequest request) {
        return lawyerService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        lawyerService.delete(id);
        return new MessageResponse("Lawyer deleted successfully.");
    }
}
