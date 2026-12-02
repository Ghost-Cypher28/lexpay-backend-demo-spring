package com.lexpay.api.repository;

import com.lexpay.api.domain.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByBillIdOrderByIdAsc(Long billId);

    void deleteByBillId(Long billId);

    @Modifying
    @Query("delete from Task t where t.bill.id in (select b.id from Bill b where b.lawFirm.id = :firmId)")
    void deleteByLawFirmId(@Param("firmId") Long firmId);
}
