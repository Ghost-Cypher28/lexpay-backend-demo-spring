package com.lexpay.api.repository;

import com.lexpay.api.entity.TaskScale;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskScaleRepository extends JpaRepository<TaskScale, Long> {

    List<TaskScale> findAllByOrderBySortOrderAsc();

    Optional<TaskScale> findByCode(String code);
}
