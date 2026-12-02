package com.lexpay.api.service;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.common.Paging;
import com.lexpay.api.common.exception.BadRequestException;
import com.lexpay.api.common.exception.ConflictException;
import com.lexpay.api.common.exception.NotFoundException;
import com.lexpay.api.domain.LawFirm;
import com.lexpay.api.domain.Lawyer;
import com.lexpay.api.domain.enums.EntityStatus;
import com.lexpay.api.dto.LawyerDtos.LawyerRequest;
import com.lexpay.api.dto.LawyerDtos.LawyerResponse;
import com.lexpay.api.repository.LawFirmRepository;
import com.lexpay.api.repository.LawyerRepository;
import com.lexpay.api.security.AuthUser;
import com.lexpay.api.security.CurrentUser;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class LawyerService {

    private final LawyerRepository lawyerRepository;
    private final LawFirmRepository lawFirmRepository;
    private final CurrentUser currentUser;
    private final DtoMapper mapper;

    public LawyerService(LawyerRepository lawyerRepository,
                         LawFirmRepository lawFirmRepository,
                         CurrentUser currentUser,
                         DtoMapper mapper) {
        this.lawyerRepository = lawyerRepository;
        this.lawFirmRepository = lawFirmRepository;
        this.currentUser = currentUser;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<LawyerResponse> list(String search, String specialization, EntityStatus status,
                                             int page, int size) {
        Long firmScope = currentUser.scopeFirmId();

        Specification<Lawyer> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (firmScope != null) {
                predicates.add(cb.equal(root.get("lawFirm").get("id"), firmScope));
            }
            if (search != null && !search.isBlank()) {
                String like = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("email")), like),
                        cb.like(cb.lower(root.get("phone")), like)));
            }
            if (specialization != null && !specialization.isBlank()) {
                predicates.add(cb.like(root.get("specialization"), "%" + specialization.trim() + "%"));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Lawyer> result = lawyerRepository.findAll(specification,
                Paging.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result, mapper::toLawyer);
    }

    @Transactional(readOnly = true)
    public LawyerResponse get(Long id) {
        Lawyer lawyer = find(id);
        currentUser.assertFirmAccess(lawyer.getLawFirmId());
        return mapper.toLawyer(lawyer);
    }

    @Transactional
    public LawyerResponse create(LawyerRequest request) {
        AuthUser actor = currentUser.actor();
        LawFirm firm = resolveFirm(actor, request.lawFirmId());

        if (lawyerRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("This email is already registered.");
        }

        Lawyer lawyer = new Lawyer();
        lawyer.setLawFirm(firm);
        apply(lawyer, request);
        lawyerRepository.save(lawyer);
        return mapper.toLawyer(lawyer);
    }

    @Transactional
    public LawyerResponse update(Long id, LawyerRequest request) {
        AuthUser actor = currentUser.actor();
        Lawyer lawyer = find(id);
        currentUser.assertFirmAccess(lawyer.getLawFirmId());

        if (lawyerRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new ConflictException("This email is already registered.");
        }

        if (actor.superAdmin() && request.lawFirmId() != null) {
            LawFirm firm = lawFirmRepository.findById(request.lawFirmId())
                    .orElseThrow(() -> new NotFoundException("Law firm not found."));
            lawyer.setLawFirm(firm);
        }

        apply(lawyer, request);
        lawyerRepository.save(lawyer);
        return mapper.toLawyer(lawyer);
    }

    @Transactional
    public void delete(Long id) {
        Lawyer lawyer = find(id);
        currentUser.assertFirmAccess(lawyer.getLawFirmId());
        lawyerRepository.delete(lawyer);
    }

    private Lawyer find(Long id) {
        return lawyerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Lawyer not found."));
    }

    private LawFirm resolveFirm(AuthUser actor, Long requestedFirmId) {
        Long firmId = currentUser.resolveFirmForCreate(requestedFirmId);
        if (!actor.superAdmin() && !firmId.equals(actor.firmId())) {
            throw new BadRequestException("You cannot create a lawyer for another law firm.");
        }
        return lawFirmRepository.findById(firmId)
                .orElseThrow(() -> new NotFoundException("Law firm not found."));
    }

    private void apply(Lawyer lawyer, LawyerRequest request) {
        lawyer.setName(request.name());
        lawyer.setExperienceLevel(request.experienceLevel());
        lawyer.setEmail(request.email());
        lawyer.setAddress(request.address());
        lawyer.setPhone(request.phone());
        lawyer.setSpecialization(mapper.writeSpecialization(request.specialization()));
        lawyer.setStatus(request.status());
    }
}
