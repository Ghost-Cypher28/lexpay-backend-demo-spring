package com.lexpay.api.service;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.common.Paging;
import com.lexpay.api.common.exception.ConflictException;
import com.lexpay.api.common.exception.NotFoundException;
import com.lexpay.api.entity.LawFirm;
import com.lexpay.api.entity.enums.EntityStatus;
import com.lexpay.api.dto.LawFirmDtos.LawFirmRequest;
import com.lexpay.api.dto.LawFirmDtos.LawFirmResponse;
import com.lexpay.api.repository.BillRepository;
import com.lexpay.api.repository.CalendarEventRepository;
import com.lexpay.api.repository.ClientRepository;
import com.lexpay.api.repository.LawFirmRepository;
import com.lexpay.api.repository.LawyerRepository;
import com.lexpay.api.repository.TaskRepository;
import com.lexpay.api.repository.TransactionRepository;
import com.lexpay.api.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class LawFirmService {

    private final LawFirmRepository lawFirmRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final TransactionRepository transactionRepository;
    private final CalendarEventRepository calendarEventRepository;
    private final BillRepository billRepository;
    private final ClientRepository clientRepository;
    private final LawyerRepository lawyerRepository;
    private final DtoMapper mapper;

    public LawFirmService(LawFirmRepository lawFirmRepository,
                          UserRepository userRepository,
                          TaskRepository taskRepository,
                          TransactionRepository transactionRepository,
                          CalendarEventRepository calendarEventRepository,
                          BillRepository billRepository,
                          ClientRepository clientRepository,
                          LawyerRepository lawyerRepository,
                          DtoMapper mapper) {
        this.lawFirmRepository = lawFirmRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.transactionRepository = transactionRepository;
        this.calendarEventRepository = calendarEventRepository;
        this.billRepository = billRepository;
        this.clientRepository = clientRepository;
        this.lawyerRepository = lawyerRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<LawFirmResponse> list(String search, EntityStatus status, int page, int size) {
        Specification<LawFirm> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (search != null && !search.isBlank()) {
                String like = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("email")), like)));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<LawFirm> result = lawFirmRepository.findAll(specification,
                Paging.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result, firm -> mapper.toLawFirm(firm, userRepository.countByFirm(firm.getId())));
    }

    @Transactional(readOnly = true)
    public LawFirmResponse get(Long id) {
        LawFirm firm = find(id);
        return mapper.toLawFirm(firm, userRepository.countByFirm(firm.getId()));
    }

    @Transactional
    public LawFirmResponse create(LawFirmRequest request) {
        if (request.email() != null && !request.email().isBlank()
                && lawFirmRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("This firm email is already in use.");
        }

        LawFirm firm = new LawFirm();
        apply(firm, request);
        lawFirmRepository.save(firm);
        return mapper.toLawFirm(firm, 0);
    }

    @Transactional
    public LawFirmResponse update(Long id, LawFirmRequest request) {
        LawFirm firm = find(id);
        if (request.email() != null && !request.email().isBlank()
                && lawFirmRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new ConflictException("This firm email is already in use.");
        }
        apply(firm, request);
        lawFirmRepository.save(firm);
        return mapper.toLawFirm(firm, userRepository.countByFirm(firm.getId()));
    }

    /**
     * Deletes a firm and its dependent records, mirroring the Laravel cascade rules.
     * Users and lawyers are unassigned rather than deleted.
     */
    @Transactional
    public void delete(Long id) {
        LawFirm firm = find(id);
        taskRepository.deleteByLawFirmId(id);
        transactionRepository.deleteByLawFirm_Id(id);
        calendarEventRepository.deleteByLawFirm_Id(id);
        billRepository.deleteByLawFirm_Id(id);
        clientRepository.deleteByLawFirm_Id(id);
        lawyerRepository.unassignFirm(id);
        userRepository.unassignFirm(id);
        lawFirmRepository.delete(firm);
    }

    private LawFirm find(Long id) {
        return lawFirmRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Law firm not found."));
    }

    private void apply(LawFirm firm, LawFirmRequest request) {
        firm.setName(request.name());
        firm.setEmail(request.email());
        firm.setPhone(request.phone());
        firm.setAddress(request.address());
        firm.setCity(request.city());
        firm.setZip(request.zip());
        firm.setStatus(request.status());
    }
}
