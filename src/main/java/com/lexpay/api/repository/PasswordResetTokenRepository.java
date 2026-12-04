package com.lexpay.api.repository;

import com.lexpay.api.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByEmailIgnoreCaseAndToken(String email, String token);

    void deleteByEmailIgnoreCase(String email);

    void deleteByEmailIgnoreCaseAndToken(String email, String token);
}
