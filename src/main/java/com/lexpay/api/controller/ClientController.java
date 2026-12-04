package com.lexpay.api.controller;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.entity.enums.EntityStatus;
import com.lexpay.api.dto.ClientDtos.ClientDetailResponse;
import com.lexpay.api.dto.ClientDtos.ClientRequest;
import com.lexpay.api.dto.ClientDtos.ClientResponse;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.service.ClientService;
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
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public PageResponse<ClientResponse> list(
             @RequestParam(required = false) String search,
             @RequestParam(required = false) Long clientTypeId,
             @RequestParam(required = false) EntityStatus status,
             @RequestParam(defaultValue = "1") int page,
             @RequestParam(defaultValue = "10") int size) {
        return clientService.list(search, clientTypeId, status, page, size);
    }

    @GetMapping("/{id}")
    public ClientDetailResponse get(@PathVariable Long id) {
        return clientService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse create(@Valid @RequestBody ClientRequest request) {
        return clientService.create(request);
    }

    @PutMapping("/{id}")
    public ClientResponse update(@PathVariable Long id, @Valid @RequestBody ClientRequest request) {
        return clientService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        clientService.delete(id);
        return new MessageResponse("Client deleted successfully.");
    }

    @PatchMapping("/{id}/toggle-status")
    public ClientResponse toggleStatus(@PathVariable Long id) {
        return clientService.toggleStatus(id);
    }

    @GetMapping("/export")
    public List<ClientResponse> export() {
        return clientService.export();
    }
}
