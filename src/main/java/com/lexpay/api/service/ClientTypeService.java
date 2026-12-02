package com.lexpay.api.service;

import com.lexpay.api.common.exception.ConflictException;
import com.lexpay.api.common.exception.NotFoundException;
import com.lexpay.api.domain.ClientType;
import com.lexpay.api.dto.ClientTypeDtos.ClientTypeRequest;
import com.lexpay.api.dto.ClientTypeDtos.ClientTypeResponse;
import com.lexpay.api.repository.ClientRepository;
import com.lexpay.api.repository.ClientTypeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClientTypeService {

    private final ClientTypeRepository clientTypeRepository;
    private final ClientRepository clientRepository;
    private final DtoMapper mapper;

    public ClientTypeService(ClientTypeRepository clientTypeRepository,
                             ClientRepository clientRepository,
                             DtoMapper mapper) {
        this.clientTypeRepository = clientTypeRepository;
        this.clientRepository = clientRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ClientTypeResponse> list() {
        return clientTypeRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(type -> mapper.toClientType(type, clientRepository.countByClientTypeId(type.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientTypeResponse get(Long id) {
        ClientType type = find(id);
        return mapper.toClientType(type, clientRepository.countByClientTypeId(id));
    }

    @Transactional
    public ClientTypeResponse create(ClientTypeRequest request) {
        if (clientTypeRepository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("A client type with this name already exists.");
        }
        ClientType type = new ClientType();
        type.setName(request.name());
        type.setDescription(request.description());
        clientTypeRepository.save(type);
        return mapper.toClientType(type, 0);
    }

    @Transactional
    public ClientTypeResponse update(Long id, ClientTypeRequest request) {
        ClientType type = find(id);
        clientTypeRepository.findByNameIgnoreCase(request.name())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("A client type with this name already exists.");
                });
        type.setName(request.name());
        type.setDescription(request.description());
        clientTypeRepository.save(type);
        return mapper.toClientType(type, clientRepository.countByClientTypeId(id));
    }

    @Transactional
    public void delete(Long id) {
        ClientType type = find(id);
        if (clientRepository.countByClientTypeId(id) > 0) {
            throw new ConflictException("This client type is in use and cannot be deleted.");
        }
        clientTypeRepository.delete(type);
    }

    private ClientType find(Long id) {
        return clientTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Client type not found."));
    }
}
