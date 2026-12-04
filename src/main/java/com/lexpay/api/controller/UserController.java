package com.lexpay.api.controller;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.entity.enums.UserRole;
import com.lexpay.api.entity.enums.UserStatus;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.dto.UserDtos.BulkUserActionRequest;
import com.lexpay.api.dto.UserDtos.BulkUserActionResponse;
import com.lexpay.api.dto.UserDtos.CreateUserRequest;
import com.lexpay.api.dto.UserDtos.UpdateUserRequest;
import com.lexpay.api.dto.UserDtos.UserResponse;
import com.lexpay.api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public PageResponse<UserResponse> list(
             @RequestParam(required = false) String search,
             @RequestParam(required = false) UserRole role,
             @RequestParam(required = false) UserStatus status,
             @RequestParam(required = false) Long lawFirmId,
             @RequestParam(defaultValue = "1") int page,
             @RequestParam(defaultValue = "10") int size) {
        return userService.list(search, role, status, lawFirmId, page, size);
    }

    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) {
        return userService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return userService.create(request);
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return userService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        userService.delete(id);
        return new MessageResponse("User deleted successfully.");
    }

    @PostMapping("/bulk")
    public BulkUserActionResponse bulk(@Valid @RequestBody BulkUserActionRequest request) {
        return userService.bulkAction(request);
    }
}
