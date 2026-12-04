package com.lexpay.api.service;

import com.lexpay.api.common.exception.NotFoundException;
import com.lexpay.api.entity.TaskScale;
import com.lexpay.api.dto.TaskScaleDtos.TaskScaleResponse;
import com.lexpay.api.repository.SubTaskRepository;
import com.lexpay.api.repository.TaskScaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskScaleService {

    private final TaskScaleRepository taskScaleRepository;
    private final SubTaskRepository subTaskRepository;
    private final DtoMapper mapper;

    public TaskScaleService(TaskScaleRepository taskScaleRepository,
                            SubTaskRepository subTaskRepository,
                            DtoMapper mapper) {
        this.taskScaleRepository = taskScaleRepository;
        this.subTaskRepository = subTaskRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<TaskScaleResponse> list() {
        return taskScaleRepository.findAllByOrderBySortOrderAsc().stream()
                .map(this::withSubTasks)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskScaleResponse get(Long id) {
        TaskScale scale = taskScaleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task scale not found."));
        return withSubTasks(scale);
    }

    private TaskScaleResponse withSubTasks(TaskScale scale) {
        return mapper.toTaskScale(scale, subTaskRepository.findByTaskScaleIdOrderBySortOrderAsc(scale.getId()));
    }
}
