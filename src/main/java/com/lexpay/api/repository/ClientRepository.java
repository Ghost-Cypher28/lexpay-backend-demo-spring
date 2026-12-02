package com.lexpay.api.repository;

import com.lexpay.api.domain.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long>, JpaSpecificationExecutor<Client> {

    Optional<Client> findByIdAndLawFirm_Id(Long id, Long lawFirmId);

    @Query("select c from Client c where c.lawFirm.id = :firmId order by c.id desc")
    List<Client> findLatestForFirm(@Param("firmId") Long firmId, org.springframework.data.domain.Pageable pageable);

    boolean existsByEmailIgnoreCaseAndLawFirm_Id(String email, Long lawFirmId);

    boolean existsByEmailIgnoreCaseAndLawFirm_IdAndIdNot(String email, Long lawFirmId, Long id);

    @Query("select count(c) from Client c where (:firmId is null or c.lawFirm.id = :firmId)")
    long countByFirm(@Param("firmId") Long firmId);

    @Query("select count(c) from Client c where c.clientType.id = :clientTypeId")
    long countByClientTypeId(@Param("clientTypeId") Long clientTypeId);

    void deleteByLawFirm_Id(Long lawFirmId);
}
