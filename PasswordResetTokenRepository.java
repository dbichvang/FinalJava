package com.tanlinh.shopease.auth.repositories;
import org.springframework.data.jpa.repository.JpaRepository;

import com.tanlinh.shopease.auth.entities.PasswordResetToken;

import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {
    Optional<PasswordResetToken> findByToken(String token);
}
