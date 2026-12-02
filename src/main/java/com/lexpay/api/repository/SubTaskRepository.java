package com.lexpay.api.repository;

import com.lexpay.api.domain.SubTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubTaskRepository extends JpaRepository<SubTask, Long> {

    List<SubTask> findByTaskScaleIdOrderBySortOrderAsc(Long taskScaleId);

    boolean existsByIdAndTaskScaleId(Long id, Long taskScaleId);
}
