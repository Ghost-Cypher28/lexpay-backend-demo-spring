package com.lexpay.api.controller;

import com.lexpay.api.dto.CalendarDtos.EventRequest;
import com.lexpay.api.dto.CalendarDtos.EventResponse;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.dto.Summaries.BillOption;
import com.lexpay.api.service.CalendarService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/calendar")
public class CalendarController {

    private final CalendarService calendarService;

    public CalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    @GetMapping("/events")
    public List<EventResponse> list(
             @RequestParam(required = false) Long lawFirmId) {
        return calendarService.list(lawFirmId);
    }

    @GetMapping("/events/{id}")
    public EventResponse get(@PathVariable Long id) {
        return calendarService.get(id);
    }

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse create(@Valid @RequestBody EventRequest request) {
        return calendarService.create(request);
    }

    @PutMapping("/events/{id}")
    public EventResponse update(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
        return calendarService.update(id, request);
    }

    @DeleteMapping("/events/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        calendarService.delete(id);
        return new MessageResponse("Event deleted successfully.");
    }

    @GetMapping("/bill-options")
    public List<BillOption> billOptions() {
        return calendarService.billOptions();
    }
}
