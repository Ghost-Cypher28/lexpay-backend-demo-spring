package com.lexpay.api.controller;

import com.lexpay.api.dto.TaskScaleDtos.TaskScaleResponse;
import com.lexpay.api.service.TaskScaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Task scales", description = "The billing catalog of task scales and sub-tasks")
@RestController
@RequestMapping("/api/task-scales")
public class TaskScaleController {

    private final TaskScaleService taskScaleService;

    public TaskScaleController(TaskScaleService taskScaleService) {
        this.taskScaleService = taskScaleService;
    }

    @Operation(summary = "List task scales with their sub-tasks")
    @GetMapping
    public List<TaskScaleResponse> list() {
        return taskScaleService.list();
    }

    @Operation(summary = "Get a task scale with its sub-tasks")
    @GetMapping("/{id}")
    public TaskScaleResponse get(@PathVariable Long id) {
        return taskScaleService.get(id);
    }
}
