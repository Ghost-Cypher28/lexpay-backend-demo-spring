package com.lexpay.api.controller;

import com.lexpay.api.dto.AuthDtos.ForgotPasswordRequest;
import com.lexpay.api.dto.AuthDtos.ForgotPasswordResponse;
import com.lexpay.api.dto.AuthDtos.LoginRequest;
import com.lexpay.api.dto.AuthDtos.LoginResponse;
import com.lexpay.api.dto.AuthDtos.RegisterRequest;
import com.lexpay.api.dto.AuthDtos.ResendVerificationRequest;
import com.lexpay.api.dto.AuthDtos.ResetPasswordRequest;
import com.lexpay.api.dto.AuthDtos.VerificationResponse;
import com.lexpay.api.dto.AuthDtos.VerifyEmailRequest;
import com.lexpay.api.dto.MessageResponse;
import com.lexpay.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication", description = "Registration, login, email verification and password reset")
@SecurityRequirements
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Register a new staff account",
            description = "Creates an active staff account and returns the email verification token.")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public VerificationResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @Operation(summary = "Log in", description = "Returns a JWT access token and the authenticated user profile.")
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Verify an email address", description = "Consumes the verification token issued at registration.")
    @PostMapping("/verify-email")
    public MessageResponse verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        return authService.verifyEmail(request);
    }

    @Operation(summary = "Resend the verification token")
    @PostMapping("/resend-verification")
    public VerificationResponse resendVerification(@Valid @RequestBody ResendVerificationRequest request) {
        return authService.resendVerification(request);
    }

    @Operation(summary = "Request a password reset",
            description = "Generates a reset token. In this API-only build the token is returned in the response.")
    @PostMapping("/forgot-password")
    public ForgotPasswordResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @Operation(summary = "Reset a password using a reset token")
    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }
}
