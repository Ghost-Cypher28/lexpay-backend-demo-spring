package com.lexpay.api.controller;

import com.lexpay.api.dto.ClientTypeDtos.ClientTypeRequest;
import com.lexpay.api.dto.ClientTypeDtos.ClientTypeResponse;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.service.ClientTypeService;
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

@RestController
@RequestMapping("/api/client-types")
public class ClientTypeController {

    private final ClientTypeService clientTypeService;

    public ClientTypeController(ClientTypeService clientTypeService) {
        this.clientTypeService = clientTypeService;
    }

    @GetMapping
    public List<ClientTypeResponse> list() {
        return clientTypeService.list();
    }

    @GetMapping("/{id}")
    public ClientTypeResponse get(@PathVariable Long id) {
        return clientTypeService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientTypeResponse create(@Valid @RequestBody ClientTypeRequest request) {
        return clientTypeService.create(request);
    }

    @PutMapping("/{id}")
    public ClientTypeResponse update(@PathVariable Long id, @Valid @RequestBody ClientTypeRequest request) {
        return clientTypeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        clientTypeService.delete(id);
        return new MessageResponse("Client type deleted successfully.");
    }
}
