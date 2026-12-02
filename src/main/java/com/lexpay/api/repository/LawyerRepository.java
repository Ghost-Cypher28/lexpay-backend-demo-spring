package com.lexpay.api.repository;

import com.lexpay.api.domain.Lawyer;
import com.lexpay.api.domain.enums.EntityStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LawyerRepository extends JpaRepository<Lawyer, Long>, JpaSpecificationExecutor<Lawyer> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Query("select count(l) from Lawyer l where (:firmId is null or l.lawFirm.id = :firmId)")
    long countByFirm(@Param("firmId") Long firmId);

    @Query("select count(l) from Lawyer l where (:firmId is null or l.lawFirm.id = :firmId) and l.status = :status")
    long countByFirmAndStatus(@Param("firmId") Long firmId, @Param("status") EntityStatus status);

    @Modifying
    @Query("update Lawyer l set l.lawFirm = null where l.lawFirm.id = :firmId")
    int unassignFirm(@Param("firmId") Long firmId);
}
