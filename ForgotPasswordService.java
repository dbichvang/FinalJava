package com.tanlinh.shopease.auth.services;
import com.tanlinh.shopease.auth.entities.PasswordResetToken;
import com.tanlinh.shopease.auth.entities.User;
import com.tanlinh.shopease.auth.repositories.PasswordResetTokenRepository;
import com.tanlinh.shopease.repositories.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ForgotPasswordService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final EmailService emailService;

    public void sendResetLink(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email không tồn tại!"));

        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiryDate(LocalDateTime.now().plusMinutes(15))
                .build();

        tokenRepository.save(resetToken);

        String link = "http://localhost:3000/reset-password?token=" + token;

        emailService.sendEmail(
                user.getEmail(),
                "Đặt lại mật khẩu",
                "Nhấn vào liên kết sau để đặt lại mật khẩu của bạn:\n" + link
        );
    }
}
