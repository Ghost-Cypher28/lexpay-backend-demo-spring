package com.lexpay.api.service;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.common.Paging;
import com.lexpay.api.common.exception.BadRequestException;
import com.lexpay.api.common.exception.ConflictException;
import com.lexpay.api.common.exception.NotFoundException;
import com.lexpay.api.entity.Bill;
import com.lexpay.api.entity.Transaction;
import com.lexpay.api.entity.enums.BillStatus;
import com.lexpay.api.entity.enums.TransactionStatus;
import com.lexpay.api.dto.TransactionDtos.TransactionBillOption;
import com.lexpay.api.dto.TransactionDtos.TransactionRequest;
import com.lexpay.api.dto.TransactionDtos.TransactionResponse;
import com.lexpay.api.repository.BillRepository;
import com.lexpay.api.repository.TransactionRepository;
import com.lexpay.api.security.AuthUser;
import com.lexpay.api.security.CurrentUser;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final BillRepository billRepository;
    private final CurrentUser currentUser;
    private final DtoMapper mapper;

    public TransactionService(TransactionRepository transactionRepository,
                              BillRepository billRepository,
                              CurrentUser currentUser,
                              DtoMapper mapper) {
        this.transactionRepository = transactionRepository;
        this.billRepository = billRepository;
        this.currentUser = currentUser;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> list(String search, int page, int size) {
        return PageResponse.from(
                transactionRepository.findAll(listSpecification(search),
                        Paging.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))),
                mapper::toTransaction);
    }

    @Transactional(readOnly = true)
    public TransactionResponse get(Long id) {
        Transaction transaction = find(id);
        currentUser.assertFirmAccess(transaction.getLawFirmId());
        return mapper.toTransaction(transaction);
    }

    @Transactional(readOnly = true)
    public List<TransactionBillOption> billOptions() {
        Long scope = currentUser.scopeFirmId();
        return billRepository.findUnpaid(scope).stream()
                .map(bill -> {
                    BigDecimal totalPaid = safeAmount(transactionRepository.sumAmountPaidByBillId(bill.getId()));
                    BigDecimal total = bill.getTotal() != null ? bill.getTotal() : BigDecimal.ZERO;
                    return new TransactionBillOption(
                            bill.getId(),
                            bill.getCaseNumber(),
                            bill.getCaseTitle(),
                            total,
                            totalPaid,
                            total.subtract(totalPaid).setScale(2, RoundingMode.HALF_UP),
                            bill.getStatus()
                    );
                })
                .toList();
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        Bill bill = billRepository.findById(request.billId())
                .orElseThrow(() -> new NotFoundException("Bill not found."));
        currentUser.assertFirmAccess(bill.getLawFirmId());

        String reference = resolveReference(request.transactionRef());

        Transaction transaction = new Transaction();
        transaction.setUuid(UUID.randomUUID().toString());
        transaction.setLawFirm(bill.getLawFirm());
        transaction.setBill(bill);
        transaction.setTransactionRef(reference);
        transaction.setAmountPaid(request.amountPaid());
        transaction.setPaymentDate(request.paymentDate());
        transaction.setPaymentMethod(request.paymentMethod());
        transaction.setNotes(request.notes());
        transaction.setStatus(request.status() != null ? request.status() : TransactionStatus.COMPLETED);
        transactionRepository.save(transaction);

        recalculateBillStatus(bill.getId());
        return mapper.toTransaction(transaction);
    }

    @Transactional
    public TransactionResponse update(Long id, TransactionRequest request) {
        Transaction transaction = find(id);
        currentUser.assertFirmAccess(transaction.getLawFirmId());

        Bill bill = billRepository.findById(request.billId())
                .orElseThrow(() -> new NotFoundException("Bill not found."));
        currentUser.assertFirmAccess(bill.getLawFirmId());
        if (!Objects.equals(bill.getLawFirmId(), transaction.getLawFirmId())) {
            throw new BadRequestException("The selected bill belongs to a different law firm.");
        }

        Long previousBillId = transaction.getBill().getId();

        if (request.transactionRef() != null && !request.transactionRef().isBlank()) {
            String reference = request.transactionRef().trim();
            if (!reference.equals(transaction.getTransactionRef())
                    && transactionRepository.existsByTransactionRef(reference)) {
                throw new ConflictException("This transaction reference is already in use.");
            }
            transaction.setTransactionRef(reference);
        }

        transaction.setBill(bill);
        transaction.setAmountPaid(request.amountPaid());
        transaction.setPaymentDate(request.paymentDate());
        transaction.setPaymentMethod(request.paymentMethod());
        transaction.setNotes(request.notes());
        if (request.status() != null) {
            transaction.setStatus(request.status());
        }
        transactionRepository.save(transaction);

        recalculateBillStatus(bill.getId());
        if (!Objects.equals(previousBillId, bill.getId())) {
            recalculateBillStatus(previousBillId);
        }
        return mapper.toTransaction(transaction);
    }

    @Transactional
    public void delete(Long id) {
        Transaction transaction = find(id);
        currentUser.assertFirmAccess(transaction.getLawFirmId());
        Long billId = transaction.getBill().getId();
        transactionRepository.delete(transaction);
        recalculateBillStatus(billId);
    }

    private void recalculateBillStatus(Long billId) {
        Bill bill = billRepository.findById(billId).orElse(null);
        if (bill == null) {
            return;
        }
        BigDecimal totalPaid = safeAmount(transactionRepository.sumAmountPaidByBillId(billId));
        BigDecimal total = bill.getTotal() != null ? bill.getTotal() : BigDecimal.ZERO;

        if (totalPaid.compareTo(total) >= 0) {
            bill.setStatus(BillStatus.PAID);
        } else if (totalPaid.signum() > 0) {
            bill.setStatus(BillStatus.PARTIAL);
        } else {
            bill.setStatus(BillStatus.DRAFT);
        }
        billRepository.save(bill);
    }

    private Specification<Transaction> listSpecification(String search) {
        Long firmScope = currentUser.scopeFirmId();
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (firmScope != null) {
                predicates.add(cb.equal(root.get("lawFirm").get("id"), firmScope));
            }
            if (search != null && !search.isBlank()) {
                String like = "%" + search.trim().toLowerCase() + "%";
                Join<Object, Object> bill = root.join("bill");
                predicates.add(cb.or(
                        cb.like(cb.lower(bill.get("caseNumber")), like),
                        cb.like(cb.lower(bill.get("caseTitle")), like),
                        cb.like(cb.lower(root.get("transactionRef")), like)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Transaction find(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Transaction not found."));
    }

    private String resolveReference(String requested) {
        if (requested != null && !requested.isBlank()) {
            String reference = requested.trim();
            if (transactionRepository.existsByTransactionRef(reference)) {
                throw new ConflictException("This transaction reference is already in use.");
            }
            return reference;
        }

        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String reference;
        do {
            reference = "TXN-" + datePart + "-"
                    + String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
        } while (transactionRepository.existsByTransactionRef(reference));
        return reference;
    }

    private BigDecimal safeAmount(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
