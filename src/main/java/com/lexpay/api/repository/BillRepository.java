package com.lexpay.api.repository;

import com.lexpay.api.domain.Bill;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long>, JpaSpecificationExecutor<Bill> {

    Optional<Bill> findByIdAndLawFirm_Id(Long id, Long lawFirmId);

    boolean existsByLawFirm_IdAndCaseNumber(Long lawFirmId, String caseNumber);

    boolean existsByLawFirm_IdAndCaseNumberAndIdNot(Long lawFirmId, String caseNumber, Long id);

    Optional<Bill> findTopByLawFirm_IdAndCaseNumberStartingWithOrderByCaseNumberDesc(Long lawFirmId, String prefix);

    @Query("select count(b) from Bill b where (:firmId is null or b.lawFirm.id = :firmId)")
    long countByFirm(@Param("firmId") Long firmId);

    @Query("select b.status, count(b) from Bill b where (:firmId is null or b.lawFirm.id = :firmId) group by b.status")
    List<Object[]> countGroupedByStatus(@Param("firmId") Long firmId);

    @Query("select b from Bill b where (:firmId is null or b.lawFirm.id = :firmId) and b.billDate >= :from")
    List<Bill> findFromDate(@Param("firmId") Long firmId, @Param("from") LocalDate from);

    @Query("select b from Bill b where (:firmId is null or b.lawFirm.id = :firmId) order by b.createdAt desc")
    List<Bill> findRecent(@Param("firmId") Long firmId, Pageable pageable);

    @Query("select b.client.id, b.client.clientName, count(b) from Bill b " +
            "where (:firmId is null or b.lawFirm.id = :firmId) " +
            "group by b.client.id, b.client.clientName order by count(b) desc")
    List<Object[]> findTopClients(@Param("firmId") Long firmId, Pageable pageable);

    @Query("select b from Bill b where b.status <> com.lexpay.api.domain.enums.BillStatus.PAID " +
            "and (:firmId is null or b.lawFirm.id = :firmId) order by b.createdAt desc")
    List<Bill> findUnpaid(@Param("firmId") Long firmId);

    List<Bill> findTop5ByClientIdOrderByCreatedAtDesc(Long clientId);

    long countByClientId(Long clientId);

    void deleteByLawFirm_Id(Long lawFirmId);
}
