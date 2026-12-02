package com.lexpay.api.controller;

import com.lexpay.api.common.PageResponse;
import com.lexpay.api.domain.enums.UserRole;
import com.lexpay.api.domain.enums.UserStatus;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.dto.UserDtos.BulkUserActionRequest;
import com.lexpay.api.dto.UserDtos.BulkUserActionResponse;
import com.lexpay.api.dto.UserDtos.CreateUserRequest;
import com.lexpay.api.dto.UserDtos.UpdateUserRequest;
import com.lexpay.api.dto.UserDtos.UserResponse;
import com.lexpay.api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Users", description = "Firm user administration (admin and super admin only)")
@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "List users", description = "Firm admins see only their own firm; super admins can filter by lawFirmId.")
    @GetMapping
    public PageResponse<UserResponse> list(
            @Parameter(description = "Matches first name, last name or email") @RequestParam(required = false) String search,
            @Parameter(description = "Role filter") @RequestParam(required = false) UserRole role,
            @Parameter(description = "Status filter") @RequestParam(required = false) UserStatus status,
            @Parameter(description = "Law firm filter (super admin only)") @RequestParam(required = false) Long lawFirmId,
            @Parameter(description = "1-based page number") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "10") int size) {
        return userService.list(search, role, status, lawFirmId, page, size);
    }

    @Operation(summary = "Get a user")
    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) {
        return userService.get(id);
    }

    @Operation(summary = "Create a user")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return userService.create(request);
    }

    @Operation(summary = "Update a user")
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return userService.update(id, request);
    }

    @Operation(summary = "Delete a user", description = "You cannot delete your own account.")
    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        userService.delete(id);
        return new MessageResponse("User deleted successfully.");
    }

    @Operation(summary = "Apply a bulk action", description = "Activate, deactivate or delete several users at once.")
    @PostMapping("/bulk")
    public BulkUserActionResponse bulk(@Valid @RequestBody BulkUserActionRequest request) {
        return userService.bulkAction(request);
    }
}
