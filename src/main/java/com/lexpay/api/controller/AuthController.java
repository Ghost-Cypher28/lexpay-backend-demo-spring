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
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public VerificationResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/verify-email")
    public MessageResponse verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        return authService.verifyEmail(request);
    }

    @PostMapping("/resend-verification")
    public VerificationResponse resendVerification(@Valid @RequestBody ResendVerificationRequest request) {
        return authService.resendVerification(request);
    }

    @PostMapping("/forgot-password")
    public ForgotPasswordResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }
}
