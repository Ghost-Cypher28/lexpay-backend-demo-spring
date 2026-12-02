package com.lexpay.api.repository;

import com.lexpay.api.domain.CalendarEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CalendarEventRepository extends JpaRepository<CalendarEvent, Long>, JpaSpecificationExecutor<CalendarEvent> {

    Optional<CalendarEvent> findByIdAndLawFirm_Id(Long id, Long lawFirmId);

    void deleteByLawFirm_Id(Long lawFirmId);

    @Modifying
    @Query("update CalendarEvent e set e.bill = null where e.bill.id = :billId")
    void clearBillReference(@Param("billId") Long billId);
}
