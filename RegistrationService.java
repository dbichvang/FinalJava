package com.tanlinh.shopease.auth.services;

import com.tanlinh.shopease.auth.dto.RegistrationRequest;
import com.tanlinh.shopease.auth.dto.RegistrationResponse;
import com.tanlinh.shopease.auth.entities.User;
import com.tanlinh.shopease.auth.repositories.UserDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RegistrationService {

    @Autowired
    private UserDetailRepository userDetailRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthorityService authorityService;

    // ====== CREATE USER ======
    public RegistrationResponse createUser(RegistrationRequest request) {
        User existing = userDetailRepository.findByEmail(request.getEmail());
        if(existing != null){
            return RegistrationResponse.builder()
                    .code(400)
                    .message("Email already exists")
                    .build();
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setEnabled(true);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setProvider("manual");
        user.setAuthorities(authorityService.getUserAuthority());

        userDetailRepository.save(user);

        return RegistrationResponse.builder()
                .code(200)
                .message("User created!")
                .build();
    }

    // ====== FIND USER ======
    public User findByEmail(String email){
        return userDetailRepository.findByEmail(email);
    }

    // ====== SAVE RESET TOKEN ======
    public void saveResetPasswordToken(User user, String token){
        user.setResetPasswordToken(token);
        userDetailRepository.save(user);
    }

    // ====== RESET PASSWORD ======
    public boolean resetPasswordWithToken(String token, String newPassword){
        User user = userDetailRepository.findByResetPasswordToken(token);

        if (user == null) return false;

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetPasswordToken(null);
        userDetailRepository.save(user);
        return true;
    }

    // ====== VERIFY USER ======
    public void verifyUser(String email) {
        User user = userDetailRepository.findByEmail(email);
        if(user != null){
            user.setEnabled(true);
            user.setVerificationCode(null);
            userDetailRepository.save(user);
        }
    }
}
