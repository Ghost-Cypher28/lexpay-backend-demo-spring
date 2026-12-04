package com.lexpay.api.repository;

import com.lexpay.api.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {

    Optional<Transaction> findByIdAndLawFirm_Id(Long id, Long lawFirmId);

    boolean existsByTransactionRef(String transactionRef);

    @Query("select coalesce(sum(t.amountPaid), 0) from Transaction t where t.bill.id = :billId")
    BigDecimal sumAmountPaidByBillId(@Param("billId") Long billId);

    void deleteByBillId(Long billId);

    void deleteByLawFirm_Id(Long lawFirmId);
}
