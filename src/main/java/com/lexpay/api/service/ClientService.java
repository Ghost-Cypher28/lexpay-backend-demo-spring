package com.lexpay.api.service;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.common.Paging;
import com.lexpay.api.common.exception.BadRequestException;
import com.lexpay.api.common.exception.ConflictException;
import com.lexpay.api.common.exception.NotFoundException;
import com.lexpay.api.domain.Client;
import com.lexpay.api.domain.ClientType;
import com.lexpay.api.domain.LawFirm;
import com.lexpay.api.domain.enums.EntityStatus;
import com.lexpay.api.dto.ClientDtos.ClientDetailResponse;
import com.lexpay.api.dto.ClientDtos.ClientRequest;
import com.lexpay.api.dto.ClientDtos.ClientResponse;
import com.lexpay.api.repository.BillRepository;
import com.lexpay.api.repository.ClientRepository;
import com.lexpay.api.repository.ClientTypeRepository;
import com.lexpay.api.repository.LawFirmRepository;
import com.lexpay.api.security.AuthUser;
import com.lexpay.api.security.CurrentUser;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientTypeRepository clientTypeRepository;
    private final LawFirmRepository lawFirmRepository;
    private final BillRepository billRepository;
    private final CurrentUser currentUser;
    private final DtoMapper mapper;

    public ClientService(ClientRepository clientRepository,
                         ClientTypeRepository clientTypeRepository,
                         LawFirmRepository lawFirmRepository,
                         BillRepository billRepository,
                         CurrentUser currentUser,
                         DtoMapper mapper) {
        this.clientRepository = clientRepository;
        this.clientTypeRepository = clientTypeRepository;
        this.lawFirmRepository = lawFirmRepository;
        this.billRepository = billRepository;
        this.currentUser = currentUser;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<ClientResponse> list(String search, Long clientTypeId, EntityStatus status,
                                             int page, int size) {
        Long firmScope = currentUser.scopeFirmId();

        Specification<Client> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (firmScope != null) {
                predicates.add(cb.equal(root.get("lawFirm").get("id"), firmScope));
            }
            if (search != null && !search.isBlank()) {
                String like = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("clientName")), like),
                        cb.like(cb.lower(root.get("email")), like),
                        cb.like(cb.lower(root.get("phoneNumber")), like),
                        cb.like(cb.lower(root.get("clientCode")), like)));
            }
            if (clientTypeId != null) {
                predicates.add(cb.equal(root.get("clientType").get("id"), clientTypeId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Client> result = clientRepository.findAll(specification,
                Paging.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result, mapper::toClient);
    }

    @Transactional(readOnly = true)
    public ClientDetailResponse get(Long id) {
        Client client = find(id);
        currentUser.assertFirmAccess(client.getLawFirmId());
        var recentBills = billRepository.findTop5ByClientIdOrderByCreatedAtDesc(id).stream()
                .map(mapper::toBillSummary)
                .toList();
        return new ClientDetailResponse(mapper.toClient(client), recentBills);
    }

    @Transactional
    public ClientResponse create(ClientRequest request) {
        AuthUser actor = currentUser.actor();
        LawFirm firm = resolveFirm(actor, request.lawFirmId());
        ClientType type = findClientType(request.clientTypeId());

        if (clientRepository.existsByEmailIgnoreCaseAndLawFirm_Id(request.email(), firm.getId())) {
            throw new ConflictException("A client with this email already exists for this law firm.");
        }

        Client client = new Client();
        client.setLawFirm(firm);
        client.setClientCode(generateClientCode(firm.getId()));
        client.setClientName(request.clientName());
        client.setEmail(request.email());
        client.setPhoneNumber(request.phoneNumber());
        client.setAddress(request.address());
        client.setClientType(type);
        client.setStatus(request.status());

        clientRepository.save(client);
        return mapper.toClient(client);
    }

    @Transactional
    public ClientResponse update(Long id, ClientRequest request) {
        AuthUser actor = currentUser.actor();
        Client client = find(id);
        currentUser.assertFirmAccess(client.getLawFirmId());

        ClientType type = findClientType(request.clientTypeId());

        Long targetFirmId = actor.superAdmin() && request.lawFirmId() != null
                ? request.lawFirmId()
                : client.getLawFirmId();
        if (clientRepository.existsByEmailIgnoreCaseAndLawFirm_IdAndIdNot(request.email(), targetFirmId, id)) {
            throw new ConflictException("A client with this email already exists for this law firm.");
        }

        if (actor.superAdmin() && request.lawFirmId() != null) {
            LawFirm firm = lawFirmRepository.findById(request.lawFirmId())
                    .orElseThrow(() -> new NotFoundException("Law firm not found."));
            client.setLawFirm(firm);
        }

        client.setClientName(request.clientName());
        client.setEmail(request.email());
        client.setPhoneNumber(request.phoneNumber());
        client.setAddress(request.address());
        client.setClientType(type);
        client.setStatus(request.status());

        clientRepository.save(client);
        return mapper.toClient(client);
    }

    @Transactional
    public void delete(Long id) {
        Client client = find(id);
        currentUser.assertFirmAccess(client.getLawFirmId());
        if (billRepository.countByClientId(id) > 0) {
            throw new ConflictException("This client has bills and cannot be deleted.");
        }
        clientRepository.delete(client);
    }

    @Transactional
    public ClientResponse toggleStatus(Long id) {
        Client client = find(id);
        currentUser.assertFirmAccess(client.getLawFirmId());
        client.setStatus(client.getStatus() == EntityStatus.ACTIVE ? EntityStatus.INACTIVE : EntityStatus.ACTIVE);
        clientRepository.save(client);
        return mapper.toClient(client);
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> export() {
        Long firmScope = currentUser.scopeFirmId();
        Specification<Client> specification = (root, query, cb) -> firmScope == null
                ? cb.conjunction()
                : cb.equal(root.get("lawFirm").get("id"), firmScope);
        return clientRepository.findAll(specification, Sort.by(Sort.Direction.ASC, "clientCode")).stream()
                .map(mapper::toClient)
                .toList();
    }

    private Client find(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Client not found."));
    }

    private ClientType findClientType(Long id) {
        return clientTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Client type not found."));
    }

    private LawFirm resolveFirm(AuthUser actor, Long requestedFirmId) {
        Long firmId = currentUser.resolveFirmForCreate(requestedFirmId);
        if (!actor.superAdmin() && !firmId.equals(actor.firmId())) {
            throw new BadRequestException("You cannot create a client for another law firm.");
        }
        return lawFirmRepository.findById(firmId)
                .orElseThrow(() -> new NotFoundException("Law firm not found."));
    }

    private String generateClientCode(Long firmId) {
        List<Client> latest = clientRepository.findLatestForFirm(firmId, PageRequest.of(0, 1));
        if (latest.isEmpty()) {
            return "CL-0001";
        }
        String code = latest.get(0).getClientCode();
        try {
            int number = Integer.parseInt(code.substring(3));
            return "CL-" + String.format("%04d", number + 1);
        } catch (RuntimeException ex) {
            return "CL-" + String.format("%04d", latest.get(0).getId() + 1);
        }
    }
}
