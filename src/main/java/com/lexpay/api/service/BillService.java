package com.lexpay.api.service;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.common.Paging;
import com.lexpay.api.common.exception.BadRequestException;
import com.lexpay.api.common.exception.ConflictException;
import com.lexpay.api.common.exception.ForbiddenException;
import com.lexpay.api.common.exception.NotFoundException;
import com.lexpay.api.entity.Bill;
import com.lexpay.api.entity.Client;
import com.lexpay.api.entity.LawFirm;
import com.lexpay.api.entity.Lawyer;
import com.lexpay.api.entity.SubTask;
import com.lexpay.api.entity.Task;
import com.lexpay.api.entity.TaskScale;
import com.lexpay.api.entity.enums.BillStatus;
import com.lexpay.api.dto.BillDtos.BillResponse;
import com.lexpay.api.dto.BillDtos.CreateBillRequest;
import com.lexpay.api.dto.BillDtos.ExportRequest;
import com.lexpay.api.dto.BillDtos.NextCaseNumberResponse;
import com.lexpay.api.dto.BillDtos.PreviewRequest;
import com.lexpay.api.dto.BillDtos.PreviewResponse;
import com.lexpay.api.dto.BillDtos.TaskInput;
import com.lexpay.api.dto.BillDtos.TaskResponse;
import com.lexpay.api.dto.BillDtos.UpdateBillRequest;
import com.lexpay.api.repository.BillRepository;
import com.lexpay.api.repository.CalendarEventRepository;
import com.lexpay.api.repository.ClientRepository;
import com.lexpay.api.repository.LawFirmRepository;
import com.lexpay.api.repository.LawyerRepository;
import com.lexpay.api.repository.SubTaskRepository;
import com.lexpay.api.repository.TaskRepository;
import com.lexpay.api.repository.TaskScaleRepository;
import com.lexpay.api.repository.TransactionRepository;
import com.lexpay.api.security.AuthUser;
import com.lexpay.api.security.CurrentUser;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class BillService {

    private static final Map<String, BigDecimal> COMMUNICATION_FEES = Map.of(
            "8.01", new BigDecimal("2467"),
            "8.02", new BigDecimal("371"),
            "8.03", new BigDecimal("3084"),
            "8.04", new BigDecimal("3701")
    );

    private final BillRepository billRepository;
    private final TaskRepository taskRepository;
    private final TransactionRepository transactionRepository;
    private final CalendarEventRepository calendarEventRepository;
    private final ClientRepository clientRepository;
    private final LawyerRepository lawyerRepository;
    private final LawFirmRepository lawFirmRepository;
    private final TaskScaleRepository taskScaleRepository;
    private final SubTaskRepository subTaskRepository;
    private final CurrentUser currentUser;
    private final DtoMapper mapper;
    private final BigDecimal vatRate;
    private final BigDecimal defaultHourlyRate;

    public BillService(BillRepository billRepository,
                       TaskRepository taskRepository,
                       TransactionRepository transactionRepository,
                       CalendarEventRepository calendarEventRepository,
                       ClientRepository clientRepository,
                       LawyerRepository lawyerRepository,
                       LawFirmRepository lawFirmRepository,
                       TaskScaleRepository taskScaleRepository,
                       SubTaskRepository subTaskRepository,
                       CurrentUser currentUser,
                       DtoMapper mapper,
                       @Value("${app.billing.vat-rate}") BigDecimal vatRate,
                       @Value("${app.billing.default-hourly-rate}") BigDecimal defaultHourlyRate) {
        this.billRepository = billRepository;
        this.taskRepository = taskRepository;
        this.transactionRepository = transactionRepository;
        this.calendarEventRepository = calendarEventRepository;
        this.clientRepository = clientRepository;
        this.lawyerRepository = lawyerRepository;
        this.lawFirmRepository = lawFirmRepository;
        this.taskScaleRepository = taskScaleRepository;
        this.subTaskRepository = subTaskRepository;
        this.currentUser = currentUser;
        this.mapper = mapper;
        this.vatRate = vatRate;
        this.defaultHourlyRate = defaultHourlyRate;
    }

    @Transactional(readOnly = true)
    public PageResponse<BillResponse> list(String search, String status, int page, int size) {
        return PageResponse.from(
                billRepository.findAll(listSpecification(search, status),
                        Paging.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))),
                bill -> mapper.toBill(bill, List.of()));
    }

    @Transactional(readOnly = true)
    public BillResponse get(Long id) {
        Bill bill = find(id);
        currentUser.assertFirmAccess(bill.getLawFirmId());
        return mapper.toBill(bill, taskRepository.findByBillIdOrderByIdAsc(id));
    }

    @Transactional
    public BillResponse create(CreateBillRequest request) {
        AuthUser actor = currentUser.actor();
        Long firmId = currentUser.resolveFirmForCreate(request.lawFirmId());
        if (!actor.superAdmin() && !firmId.equals(actor.firmId())) {
            throw new ForbiddenException("You cannot create a bill for another law firm.");
        }
        LawFirm firm = lawFirmRepository.findById(firmId)
                .orElseThrow(() -> new NotFoundException("Law firm not found."));

        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new NotFoundException("Client not found."));
        requireSameFirm(client.getLawFirmId(), firmId, "Client");

        Lawyer assignedLawyer = resolveLawyer(request.assignedLawyerId(), firmId);
        validateDates(request.billDate(), request.dueDate());

        String caseNumber = resolveCaseNumber(request.caseNumber(), firmId, null);

        List<ComputedTask> computedTasks = computeTasks(request.tasks(), firmId);
        Totals totals = calculateTotals(computedTasks);

        Bill bill = new Bill();
        bill.setUuid(UUID.randomUUID().toString());
        bill.setClient(client);
        bill.setLawFirm(firm);
        bill.setCaseTitle(request.caseTitle());
        bill.setCaseNumber(caseNumber);
        bill.setCaseParties(request.caseParties());
        bill.setStatus(request.status() != null ? request.status() : BillStatus.DRAFT);
        bill.setAssignedLawyer(assignedLawyer);
        bill.setBillDate(request.billDate());
        bill.setDueDate(request.dueDate());
        bill.setSubtotal(totals.subtotal());
        bill.setTax(totals.tax());
        bill.setTotal(totals.total());
        billRepository.save(bill);

        persistTasks(bill, computedTasks);
        return mapper.toBill(bill, taskRepository.findByBillIdOrderByIdAsc(bill.getId()));
    }

    @Transactional
    public BillResponse update(Long id, UpdateBillRequest request) {
        Bill bill = find(id);
        currentUser.assertFirmAccess(bill.getLawFirmId());
        Long firmId = bill.getLawFirmId();

        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new NotFoundException("Client not found."));
        requireSameFirm(client.getLawFirmId(), firmId, "Client");

        Lawyer assignedLawyer = resolveLawyer(request.assignedLawyerId(), firmId);
        validateDates(request.billDate(), request.dueDate());

        String caseNumber = resolveCaseNumber(request.caseNumber(), firmId, id);

        List<ComputedTask> computedTasks = computeTasks(request.tasks(), firmId);
        Totals totals = calculateTotals(computedTasks);

        bill.setClient(client);
        bill.setCaseTitle(request.caseTitle());
        bill.setCaseNumber(caseNumber);
        bill.setCaseParties(request.caseParties());
        bill.setStatus(request.status());
        bill.setAssignedLawyer(assignedLawyer);
        bill.setBillDate(request.billDate());
        bill.setDueDate(request.dueDate());
        bill.setSubtotal(totals.subtotal());
        bill.setTax(totals.tax());
        bill.setTotal(totals.total());
        billRepository.save(bill);

        taskRepository.deleteByBillId(bill.getId());
        taskRepository.flush();
        persistTasks(bill, computedTasks);

        return mapper.toBill(bill, taskRepository.findByBillIdOrderByIdAsc(bill.getId()));
    }

    @Transactional
    public void delete(Long id) {
        Bill bill = find(id);
        currentUser.assertFirmAccess(bill.getLawFirmId());
        transactionRepository.deleteByBillId(id);
        calendarEventRepository.clearBillReference(id);
        taskRepository.deleteByBillId(id);
        billRepository.delete(bill);
    }

    @Transactional
    public BillResponse markAsPaid(Long id) {
        Bill bill = find(id);
        currentUser.assertFirmAccess(bill.getLawFirmId());
        bill.setStatus(BillStatus.PAID);
        billRepository.save(bill);
        return mapper.toBill(bill, taskRepository.findByBillIdOrderByIdAsc(id));
    }

    @Transactional
    public BillResponse sendToClient(Long id) {
        Bill bill = find(id);
        currentUser.assertFirmAccess(bill.getLawFirmId());
        bill.setStatus(BillStatus.SENT);
        billRepository.save(bill);
        return mapper.toBill(bill, taskRepository.findByBillIdOrderByIdAsc(id));
    }

    @Transactional(readOnly = true)
    public List<BillResponse> export(ExportRequest request) {
        List<Bill> bills;
        if (request == null || request.ids() == null || request.ids().isEmpty()) {
            Long scope = currentUser.scopeFirmId();
            Specification<Bill> specification = (root, query, cb) -> scope == null
                    ? cb.conjunction()
                    : cb.equal(root.get("lawFirm").get("id"), scope);
            bills = billRepository.findAll(specification, Sort.by(Sort.Direction.DESC, "createdAt"));
        } else {
            Set<Long> ids = new LinkedHashSet<>(request.ids());
            bills = billRepository.findAllById(ids);
        }

        return bills.stream()
                .filter(this::canAccess)
                .map(bill -> mapper.toBill(bill, taskRepository.findByBillIdOrderByIdAsc(bill.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public NextCaseNumberResponse nextCaseNumber(Long lawFirmId) {
        Long firmId = currentUser.resolveFirmForCreate(lawFirmId);
        return new NextCaseNumberResponse(generateCaseNumber(firmId));
    }

    @Transactional(readOnly = true)
    public PreviewResponse preview(PreviewRequest request) {
        AuthUser actor = currentUser.actor();
        Client client = null;
        Long firmId;

        if (request.clientId() != null) {
            client = clientRepository.findById(request.clientId())
                    .orElseThrow(() -> new NotFoundException("Client not found."));
            firmId = client.getLawFirmId();
            if (firmId == null) {
                throw new BadRequestException("The selected client is not assigned to a law firm.");
            }
            if (!actor.superAdmin() && !Objects.equals(firmId, actor.firmId())) {
                throw new ForbiddenException("You cannot preview a bill for another law firm.");
            }
        } else {
            firmId = currentUser.resolveFirmForCreate(request.lawFirmId());
        }

        validateDates(request.billDate(), request.dueDate());

        List<ComputedTask> computedTasks = computeTasks(request.tasks(), firmId);
        Totals totals = calculateTotals(computedTasks);
        List<TaskResponse> taskResponses = computedTasks.stream().map(this::toTaskResponse).toList();

        String caseNumber = request.caseNumber() != null && !request.caseNumber().isBlank()
                ? request.caseNumber().trim()
                : generateCaseNumber(firmId);

        return new PreviewResponse(
                caseNumber,
                request.caseTitle(),
                request.caseParties(),
                mapper.toClientSummary(client),
                totals.subtotal(),
                totals.tax(),
                totals.total(),
                taskResponses
        );
    }

    private Specification<Bill> listSpecification(String search, String status) {
        Long firmScope = currentUser.scopeFirmId();
        BillStatus parsedStatus = parseStatus(status);
        boolean overdue = status != null && status.trim().equalsIgnoreCase("overdue");

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (firmScope != null) {
                predicates.add(cb.equal(root.get("lawFirm").get("id"), firmScope));
            }
            if (search != null && !search.isBlank()) {
                String like = "%" + search.trim().toLowerCase() + "%";
                Join<Object, Object> client = root.join("client");
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("caseNumber")), like),
                        cb.like(cb.lower(root.get("caseTitle")), like),
                        cb.like(cb.lower(client.get("clientName")), like)));
            }
            if (overdue) {
                predicates.add(cb.notEqual(root.get("status"), BillStatus.PAID));
                predicates.add(cb.lessThan(root.get("dueDate"), LocalDate.now()));
            } else if (parsedStatus != null) {
                predicates.add(cb.equal(root.get("status"), parsedStatus));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private BillStatus parseStatus(String status) {
        if (status == null || status.isBlank() || status.trim().equalsIgnoreCase("All Bills")
                || status.trim().equalsIgnoreCase("overdue")) {
            return null;
        }
        try {
            return BillStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid bill status: " + status);
        }
    }

    private Bill find(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Bill not found."));
    }

    private boolean canAccess(Bill bill) {
        AuthUser actor = currentUser.actor();
        return actor.superAdmin() || Objects.equals(actor.firmId(), bill.getLawFirmId());
    }

    private Lawyer resolveLawyer(Long lawyerId, Long firmId) {
        if (lawyerId == null) {
            return null;
        }
        Lawyer lawyer = lawyerRepository.findById(lawyerId)
                .orElseThrow(() -> new NotFoundException("Lawyer not found."));
        requireSameFirm(lawyer.getLawFirmId(), firmId, "Lawyer");
        return lawyer;
    }

    private void requireSameFirm(Long recordFirmId, Long firmId, String label) {
        if (!Objects.equals(recordFirmId, firmId)) {
            throw new BadRequestException(label + " does not belong to the selected law firm.");
        }
    }

    private void validateDates(LocalDate billDate, LocalDate dueDate) {
        if (dueDate.isBefore(billDate)) {
            throw new BadRequestException("Due date must be on or after bill date.");
        }
    }

    private String resolveCaseNumber(String requested, Long firmId, Long currentBillId) {
        String caseNumber = requested == null || requested.isBlank()
                ? generateCaseNumber(firmId)
                : requested.trim();

        if (caseNumber.length() > 255) {
            throw new BadRequestException("Case number must not exceed 255 characters.");
        }

        boolean exists = currentBillId == null
                ? billRepository.existsByLawFirm_IdAndCaseNumber(firmId, caseNumber)
                : billRepository.existsByLawFirm_IdAndCaseNumberAndIdNot(firmId, caseNumber, currentBillId);
        if (exists) {
            throw new ConflictException("This case number already exists for this law firm.");
        }
        return caseNumber;
    }

    private String generateCaseNumber(Long firmId) {
        String year = String.valueOf(LocalDate.now().getYear());
        String prefix = year + "/HP/";
        Optional<Bill> last = billRepository
                .findTopByLawFirm_IdAndCaseNumberStartingWithOrderByCaseNumberDesc(firmId, prefix);

        int sequence = 1;
        if (last.isPresent()) {
            String[] parts = last.get().getCaseNumber().split("/");
            if (parts.length >= 3) {
                try {
                    sequence = Integer.parseInt(parts[2]) + 1;
                } catch (NumberFormatException ignored) {
                    sequence = 1;
                }
            }
        }
        return prefix + String.format("%04d", sequence);
    }

    private List<ComputedTask> computeTasks(List<TaskInput> inputs, Long firmId) {
        if (inputs == null || inputs.isEmpty()) {
            throw new BadRequestException("At least one task is required.");
        }

        List<ComputedTask> computed = new ArrayList<>();
        for (TaskInput input : inputs) {
            Lawyer lawyer = lawyerRepository.findById(input.lawyerId())
                    .orElseThrow(() -> new NotFoundException("Lawyer not found: " + input.lawyerId()));
            requireSameFirm(lawyer.getLawFirmId(), firmId, "Lawyer");

            TaskScale scale = taskScaleRepository.findById(input.taskScaleId())
                    .orElseThrow(() -> new NotFoundException("Task scale not found: " + input.taskScaleId()));
            SubTask subTask = subTaskRepository.findById(input.subTaskId())
                    .orElseThrow(() -> new NotFoundException("Sub-task not found: " + input.subTaskId()));

            if (!subTask.getTaskScale().getId().equals(scale.getId())) {
                throw new BadRequestException("Sub-task " + subTask.getCode()
                        + " does not belong to task scale " + scale.getName() + ".");
            }

            boolean communications = "communications".equalsIgnoreCase(scale.getCode());
            BigDecimal hours;
            BigDecimal hourlyRate;
            BigDecimal amount;

            if (communications) {
                hours = BigDecimal.ZERO;
                hourlyRate = input.hourlyRate() != null ? input.hourlyRate() : BigDecimal.ZERO;
                amount = COMMUNICATION_FEES.getOrDefault(subTask.getCode(), BigDecimal.ZERO);
            } else {
                hours = input.hours();
                if (hours == null || hours.signum() <= 0) {
                    throw new BadRequestException(
                            "Hours must be greater than 0 for task scale '" + scale.getName() + "'.");
                }
                hourlyRate = input.hourlyRate() != null ? input.hourlyRate() : defaultHourlyRate;
                amount = hours.multiply(hourlyRate);
            }

            String taskName = scale.getName() + " - " + subTask.getDescription();
            if (taskName.length() > 1000) {
                taskName = taskName.substring(0, 1000);
            }

            computed.add(new ComputedTask(
                    lawyer,
                    scale,
                    subTask,
                    taskName,
                    hours.setScale(2, RoundingMode.HALF_UP),
                    hourlyRate.setScale(2, RoundingMode.HALF_UP),
                    amount.setScale(2, RoundingMode.HALF_UP),
                    input.datePerformed(),
                    input.additionalDescription()
            ));
        }
        return computed;
    }

    private Totals calculateTotals(List<ComputedTask> tasks) {
        BigDecimal subtotal = tasks.stream()
                .map(ComputedTask::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal tax = subtotal.multiply(vatRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(tax).setScale(2, RoundingMode.HALF_UP);
        return new Totals(subtotal, tax, total);
    }

    private void persistTasks(Bill bill, List<ComputedTask> computedTasks) {
        List<Task> tasks = computedTasks.stream().map(computed -> {
            Task task = new Task();
            task.setUuid(UUID.randomUUID().toString());
            task.setBill(bill);
            task.setLawyer(computed.lawyer());
            task.setTaskScale(computed.scale());
            task.setSubTask(computed.subTask());
            task.setScaleHead(computed.scale().getName());
            task.setSubTaskCode(computed.subTask().getCode());
            task.setTaskName(computed.taskName());
            task.setHours(computed.hours());
            task.setHourlyRate(computed.hourlyRate());
            task.setAmount(computed.amount());
            task.setDatePerformed(computed.datePerformed());
            task.setAdditionalDescription(computed.additionalDescription());
            return task;
        }).toList();

        taskRepository.saveAll(tasks);
    }

    private TaskResponse toTaskResponse(ComputedTask computed) {
        return new TaskResponse(
                null,
                null,
                computed.lawyer().getId(),
                computed.lawyer().getName(),
                computed.scale().getId(),
                computed.scale().getName(),
                computed.subTask().getId(),
                computed.subTask().getCode(),
                computed.taskName(),
                computed.hours(),
                computed.hourlyRate(),
                computed.amount(),
                computed.datePerformed(),
                computed.additionalDescription()
        );
    }

    private record ComputedTask(
            Lawyer lawyer,
            TaskScale scale,
            SubTask subTask,
            String taskName,
            BigDecimal hours,
            BigDecimal hourlyRate,
            BigDecimal amount,
            LocalDate datePerformed,
            String additionalDescription
    ) {
    }

    private record Totals(BigDecimal subtotal, BigDecimal tax, BigDecimal total) {
    }
}
