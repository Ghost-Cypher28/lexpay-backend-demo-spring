package com.lexpay.api.service;

import com.lexpay.api.common.exception.BadRequestException;
import com.lexpay.api.common.exception.ConflictException;
import com.lexpay.api.common.exception.ForbiddenException;
import com.lexpay.api.common.exception.NotFoundException;
import com.lexpay.api.domain.PasswordResetToken;
import com.lexpay.api.domain.User;
import com.lexpay.api.domain.enums.UserRole;
import com.lexpay.api.domain.enums.UserStatus;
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
import com.lexpay.api.dto.UserDtos.UserResponse;
import com.lexpay.api.repository.PasswordResetTokenRepository;
import com.lexpay.api.repository.UserRepository;
import com.lexpay.api.security.CurrentUser;
import com.lexpay.api.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;

@Service
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CurrentUser currentUser;
    private final DtoMapper mapper;

    public AuthService(UserRepository userRepository,
                       PasswordResetTokenRepository resetTokenRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       CurrentUser currentUser,
                       DtoMapper mapper) {
        this.userRepository = userRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.currentUser = currentUser;
        this.mapper = mapper;
    }

    @Transactional
    public VerificationResponse register(RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new BadRequestException("Password confirmation does not match.");
        }
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("This email is already registered.");
        }

        String verificationToken = randomToken();

        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setGender(request.gender());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setAddress(request.address());
        user.setNumber(request.number());
        user.setCity(request.city());
        user.setZip(request.zip());
        user.setRole(UserRole.STAFF);
        user.setStatus(UserStatus.ACTIVE);
        user.setSuperAdmin(false);
        user.setRememberToken(verificationToken);
        userRepository.save(user);

        return new VerificationResponse(user.getEmail(), verificationToken,
                "Registration successful. Verify your email using the returned token.");
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        } catch (DisabledException ex) {
            throw new ForbiddenException("Your account is inactive. Contact your administrator.");
        }

        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new NotFoundException("User not found."));

        String token = jwtService.generateToken(user);
        return new LoginResponse(token, "Bearer", jwtService.expiresInSeconds(), mapper.toUser(user));
    }

    @Transactional
    public MessageResponse verifyEmail(VerifyEmailRequest request) {
        User user = userRepository.findByEmailIgnoreCaseAndRememberToken(request.email(), request.token())
                .orElseThrow(() -> new BadRequestException(
                        "Invalid verification link or the email has already been verified."));

        if (user.hasVerifiedEmail()) {
            return new MessageResponse("Email already verified.");
        }

        user.setEmailVerifiedAt(Instant.now());
        user.setRememberToken(null);
        userRepository.save(user);
        return new MessageResponse("Email verified successfully.");
    }

    @Transactional
    public VerificationResponse resendVerification(ResendVerificationRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new NotFoundException("User not found."));

        if (user.hasVerifiedEmail()) {
            throw new BadRequestException("Email already verified.");
        }

        String token = randomToken();
        user.setRememberToken(token);
        userRepository.save(user);

        return new VerificationResponse(user.getEmail(), token, "Verification token regenerated.");
    }

    @Transactional
    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new NotFoundException("No account exists for this email address."));

        resetTokenRepository.deleteByEmailIgnoreCase(user.getEmail());
        String token = randomToken();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setEmail(user.getEmail());
        resetToken.setToken(token);
        resetTokenRepository.save(resetToken);

        return new ForgotPasswordResponse(user.getEmail(), token,
                "Password reset token generated. Use it with POST /api/auth/reset-password.");
    }

    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new BadRequestException("Password confirmation does not match.");
        }

        PasswordResetToken resetToken = resetTokenRepository
                .findByEmailIgnoreCaseAndToken(request.email(), request.token())
                .orElseThrow(() -> new BadRequestException("Invalid or expired password reset token."));

        User user = userRepository.findByEmailIgnoreCase(resetToken.getEmail())
                .orElseThrow(() -> new NotFoundException("User not found."));

        user.setPassword(passwordEncoder.encode(request.password()));
        userRepository.save(user);
        resetTokenRepository.deleteByEmailIgnoreCase(user.getEmail());

        return new MessageResponse("Password reset successfully. You can now log in.");
    }

    @Transactional(readOnly = true)
    public UserResponse me() {
        return userRepository.findById(currentUser.id())
                .map(mapper::toUser)
                .orElseThrow(() -> new NotFoundException("User not found."));
    }

    private String randomToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
