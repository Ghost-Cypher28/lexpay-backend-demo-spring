package com.lexpay.api.service;

import com.lexpay.api.common.exception.BadRequestException;
import com.lexpay.api.common.exception.NotFoundException;
import com.lexpay.api.entity.Bill;
import com.lexpay.api.entity.CalendarEvent;
import com.lexpay.api.entity.LawFirm;
import com.lexpay.api.dto.CalendarDtos.EventRequest;
import com.lexpay.api.dto.CalendarDtos.EventResponse;
import com.lexpay.api.dto.Summaries.BillOption;
import com.lexpay.api.repository.BillRepository;
import com.lexpay.api.repository.CalendarEventRepository;
import com.lexpay.api.repository.LawFirmRepository;
import com.lexpay.api.security.AuthUser;
import com.lexpay.api.security.CurrentUser;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class CalendarService {

    private final CalendarEventRepository calendarEventRepository;
    private final BillRepository billRepository;
    private final LawFirmRepository lawFirmRepository;
    private final CurrentUser currentUser;
    private final DtoMapper mapper;

    public CalendarService(CalendarEventRepository calendarEventRepository,
                           BillRepository billRepository,
                           LawFirmRepository lawFirmRepository,
                           CurrentUser currentUser,
                           DtoMapper mapper) {
        this.calendarEventRepository = calendarEventRepository;
        this.billRepository = billRepository;
        this.lawFirmRepository = lawFirmRepository;
        this.currentUser = currentUser;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<EventResponse> list(Long lawFirmId) {
        AuthUser actor = currentUser.actor();
        Long firmScope = actor.superAdmin() ? lawFirmId : actor.firmId();

        Specification<CalendarEvent> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (firmScope != null) {
                predicates.add(cb.equal(root.get("lawFirm").get("id"), firmScope));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return calendarEventRepository
                .findAll(specification, Sort.by(Sort.Direction.ASC, "startDate"))
                .stream()
                .map(mapper::toEvent)
                .toList();
    }

    @Transactional(readOnly = true)
    public EventResponse get(Long id) {
        CalendarEvent event = find(id);
        currentUser.assertFirmAccess(event.getLawFirmId());
        return mapper.toEvent(event);
    }

    @Transactional(readOnly = true)
    public List<BillOption> billOptions() {
        Long scope = currentUser.scopeFirmId();
        return billRepository.findUnpaid(scope).stream()
                .map(bill -> new BillOption(
                        bill.getId(),
                        bill.getCaseNumber(),
                        bill.getCaseTitle(),
                        bill.getLawFirmId()))
                .toList();
    }

    @Transactional
    public EventResponse create(EventRequest request) {
        Long firmId = currentUser.resolveFirmForCreate(request.lawFirmId());
        LawFirm firm = lawFirmRepository.findById(firmId)
                .orElseThrow(() -> new NotFoundException("Law firm not found."));
        validateDates(request);

        Bill bill = resolveBill(request.billId(), firmId);

        CalendarEvent event = new CalendarEvent();
        event.setEventTitle(request.eventTitle());
        event.setEventColor(request.eventColor() != null ? request.eventColor() : "bg-blue");
        event.setStartDate(request.startDate());
        event.setEndDate(request.endDate());
        event.setDescription(request.description());
        event.setBill(bill);
        event.setCaseNumber(resolveCaseNumber(request.caseNumber(), bill));
        event.setLawFirm(firm);
        calendarEventRepository.save(event);

        return mapper.toEvent(event);
    }

    @Transactional
    public EventResponse update(Long id, EventRequest request) {
        CalendarEvent event = find(id);
        currentUser.assertFirmAccess(event.getLawFirmId());

        Long firmId = currentUser.actor().superAdmin()
                ? currentUser.resolveFirmForCreate(
                        request.lawFirmId() != null ? request.lawFirmId() : event.getLawFirmId())
                : event.getLawFirmId();
        LawFirm firm = lawFirmRepository.findById(firmId)
                .orElseThrow(() -> new NotFoundException("Law firm not found."));
        validateDates(request);

        Bill bill = resolveBill(request.billId(), firmId);

        event.setEventTitle(request.eventTitle());
        event.setEventColor(request.eventColor() != null ? request.eventColor() : "bg-blue");
        event.setStartDate(request.startDate());
        event.setEndDate(request.endDate());
        event.setDescription(request.description());
        event.setBill(bill);
        event.setCaseNumber(resolveCaseNumber(request.caseNumber(), bill));
        event.setLawFirm(firm);
        calendarEventRepository.save(event);

        return mapper.toEvent(event);
    }

    @Transactional
    public void delete(Long id) {
        CalendarEvent event = find(id);
        currentUser.assertFirmAccess(event.getLawFirmId());
        calendarEventRepository.delete(event);
    }

    private CalendarEvent find(Long id) {
        return calendarEventRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Calendar event not found."));
    }

    private void validateDates(EventRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("End date must be after or equal to start date.");
        }
    }

    private Bill resolveBill(Long billId, Long firmId) {
        if (billId == null) {
            return null;
        }
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new NotFoundException("Bill not found."));
        if (!Objects.equals(bill.getLawFirmId(), firmId)) {
            throw new BadRequestException("The selected bill belongs to a different law firm.");
        }
        return bill;
    }

    private String resolveCaseNumber(String requested, Bill bill) {
        if (requested != null && !requested.isBlank()) {
            return requested.trim();
        }
        return bill != null ? bill.getCaseNumber() : null;
    }
}
