package com.lexpay.api.dto;

import com.lexpay.api.entity.enums.UserRole;
import com.lexpay.api.entity.enums.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public final class UserDtos {

    private UserDtos() {
    }

    public record UserResponse(
            Long id,
            String firstName,
            String lastName,
            String fullName,
            String gender,
            String email,
            UserRole role,
            UserStatus status,
            String address,
            String number,
            String city,
            String zip,
            Long lawFirmId,
            String lawFirmName,
            boolean superAdmin,
            boolean emailVerified,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record CreateUserRequest(
            @NotBlank @Size(max = 255) String firstName,
            @NotBlank @Size(max = 255) String lastName,
            String gender,
            @NotBlank @Email @Size(max = 191) String email,
            @NotNull UserRole role,
            @NotNull UserStatus status,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotBlank String passwordConfirmation,
            String address,
            String number,
            String city,
            String zip,
            Long lawFirmId,
            Boolean isSuperAdmin
    ) {
    }

    public record UpdateUserRequest(
            @NotBlank @Size(max = 255) String firstName,
            @NotBlank @Size(max = 255) String lastName,
            String gender,
            @NotBlank @Email @Size(max = 191) String email,
            @NotNull UserRole role,
            @NotNull UserStatus status,
            @Size(min = 8, max = 100) String password,
            String passwordConfirmation,
            String address,
            String number,
            String city,
            String zip,
            Long lawFirmId,
            Boolean isSuperAdmin
    ) {
    }

    public record UpdateProfileRequest(
            @Size(max = 15) String firstName,
            @Size(max = 20) String lastName,
            String gender,
            @Size(max = 40) String address,
            @Size(max = 20) String number,
            @Size(max = 20) String city,
            @Size(max = 10) String zip
    ) {
    }

    public enum BulkAction {
        ACTIVATE,
        DEACTIVATE,
        DELETE
    }

    public record BulkUserActionRequest(
            @NotEmpty List<Long> ids,
            @NotNull BulkAction action
    ) {
    }

    public record BulkUserActionResponse(
            int affected,
            String message
    ) {
    }
}
