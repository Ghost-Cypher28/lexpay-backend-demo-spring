package com.lexpay.api.controller;

import com.lexpay.api.dto.ClientTypeDtos.ClientTypeRequest;
import com.lexpay.api.dto.ClientTypeDtos.ClientTypeResponse;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.service.ClientTypeService;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Client types", description = "Shared catalog of client categories")
@RestController
@RequestMapping("/api/client-types")
public class ClientTypeController {

    private final ClientTypeService clientTypeService;

    public ClientTypeController(ClientTypeService clientTypeService) {
        this.clientTypeService = clientTypeService;
    }

    @Operation(summary = "List client types")
    @GetMapping
    public List<ClientTypeResponse> list() {
        return clientTypeService.list();
    }

    @Operation(summary = "Get a client type")
    @GetMapping("/{id}")
    public ClientTypeResponse get(@PathVariable Long id) {
        return clientTypeService.get(id);
    }

    @Operation(summary = "Create a client type")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientTypeResponse create(@Valid @RequestBody ClientTypeRequest request) {
        return clientTypeService.create(request);
    }

    @Operation(summary = "Update a client type")
    @PutMapping("/{id}")
    public ClientTypeResponse update(@PathVariable Long id, @Valid @RequestBody ClientTypeRequest request) {
        return clientTypeService.update(id, request);
    }

    @Operation(summary = "Delete a client type", description = "Fails when clients still reference the type.")
    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        clientTypeService.delete(id);
        return new MessageResponse("Client type deleted successfully.");
    }
}
