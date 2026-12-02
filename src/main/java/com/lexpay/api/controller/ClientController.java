package com.lexpay.api.controller;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.domain.enums.EntityStatus;
import com.lexpay.api.dto.ClientDtos.ClientDetailResponse;
import com.lexpay.api.dto.ClientDtos.ClientRequest;
import com.lexpay.api.dto.ClientDtos.ClientResponse;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.service.ClientService;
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

@Tag(name = "Clients", description = "Client records, scoped to the caller's law firm")
@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @Operation(summary = "List clients")
    @GetMapping
    public PageResponse<ClientResponse> list(
            @Parameter(description = "Matches name, email, phone or client code") @RequestParam(required = false) String search,
            @Parameter(description = "Client type filter") @RequestParam(required = false) Long clientTypeId,
            @Parameter(description = "Status filter") @RequestParam(required = false) EntityStatus status,
            @Parameter(description = "1-based page number") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "10") int size) {
        return clientService.list(search, clientTypeId, status, page, size);
    }

    @Operation(summary = "Get a client with its five most recent bills")
    @GetMapping("/{id}")
    public ClientDetailResponse get(@PathVariable Long id) {
        return clientService.get(id);
    }

    @Operation(summary = "Create a client", description = "Generates the next CL-#### code for the firm.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse create(@Valid @RequestBody ClientRequest request) {
        return clientService.create(request);
    }

    @Operation(summary = "Update a client")
    @PutMapping("/{id}")
    public ClientResponse update(@PathVariable Long id, @Valid @RequestBody ClientRequest request) {
        return clientService.update(id, request);
    }

    @Operation(summary = "Delete a client", description = "Fails if the client already has bills.")
    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        clientService.delete(id);
        return new MessageResponse("Client deleted successfully.");
    }

    @Operation(summary = "Toggle a client's active status")
    @PatchMapping("/{id}/toggle-status")
    public ClientResponse toggleStatus(@PathVariable Long id) {
        return clientService.toggleStatus(id);
    }

    @Operation(summary = "Export clients", description = "Returns every client in scope as a JSON array.")
    @GetMapping("/export")
    public List<ClientResponse> export() {
        return clientService.export();
    }
}
