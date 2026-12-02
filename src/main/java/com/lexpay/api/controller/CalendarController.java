package com.lexpay.api.controller;

import com.lexpay.api.dto.CalendarDtos.EventRequest;
import com.lexpay.api.dto.CalendarDtos.EventResponse;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.dto.Summaries.BillOption;
import com.lexpay.api.service.CalendarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Calendar", description = "Case-related calendar events")
@RestController
@RequestMapping("/api/calendar")
public class CalendarController {

    private final CalendarService calendarService;

    public CalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    @Operation(summary = "List calendar events", description = "Super admins may filter by lawFirmId.")
    @GetMapping("/events")
    public List<EventResponse> list(
            @Parameter(description = "Law firm filter (super admin only)") @RequestParam(required = false) Long lawFirmId) {
        return calendarService.list(lawFirmId);
    }

    @Operation(summary = "Get a calendar event")
    @GetMapping("/events/{id}")
    public EventResponse get(@PathVariable Long id) {
        return calendarService.get(id);
    }

    @Operation(summary = "Create a calendar event")
    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse create(@Valid @RequestBody EventRequest request) {
        return calendarService.create(request);
    }

    @Operation(summary = "Update a calendar event")
    @PutMapping("/events/{id}")
    public EventResponse update(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
        return calendarService.update(id, request);
    }

    @Operation(summary = "Delete a calendar event")
    @DeleteMapping("/events/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        calendarService.delete(id);
        return new MessageResponse("Event deleted successfully.");
    }

    @Operation(summary = "List bills available to attach to an event")
    @GetMapping("/bill-options")
    public List<BillOption> billOptions() {
        return calendarService.billOptions();
    }
}
