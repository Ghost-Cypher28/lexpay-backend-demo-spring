package com.lexpay.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank @Size(max = 255) String firstName,
            @NotBlank @Size(max = 255) String lastName,
            String gender,
            @NotBlank @Email @Size(max = 191) String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotBlank String confirmPassword,
            @NotBlank String address,
            @NotBlank String number,
            @NotBlank String city,
            @NotBlank String zip
    ) {
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {
    }

    public record VerifyEmailRequest(
            @NotBlank @Email String email,
            @NotBlank String token
    ) {
    }

    public record ResendVerificationRequest(
            @NotBlank @Email String email
    ) {
    }

    public record ForgotPasswordRequest(
            @NotBlank @Email String email
    ) {
    }

    public record ResetPasswordRequest(
            @NotBlank @Email String email,
            @NotBlank String token,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotBlank String confirmPassword
    ) {
    }

    public record VerificationResponse(
            String email,
            String verificationToken,
            String message
    ) {
    }

    public record ForgotPasswordResponse(
            String email,
            String resetToken,
            String message
    ) {
    }

    public record LoginResponse(
            String token,
            String tokenType,
            long expiresIn,
            UserDtos.UserResponse user
    ) {
    }
}
