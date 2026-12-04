package com.lexpay.api.controller;

import com.lexpay.api.dto.TaskScaleDtos.TaskScaleResponse;
import com.lexpay.api.service.TaskScaleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/task-scales")
public class TaskScaleController {

    private final TaskScaleService taskScaleService;

    public TaskScaleController(TaskScaleService taskScaleService) {
        this.taskScaleService = taskScaleService;
    }

    @GetMapping
    public List<TaskScaleResponse> list() {
        return taskScaleService.list();
    }

    @GetMapping("/{id}")
    public TaskScaleResponse get(@PathVariable Long id) {
        return taskScaleService.get(id);
    }
}
