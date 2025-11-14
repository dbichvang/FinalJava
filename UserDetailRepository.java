package com.tanlinh.shopease.auth.repositories;

import com.tanlinh.shopease.auth.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface UserDetailRepository extends JpaRepository<User, UUID> {
    User findByEmail(String email);
    User findByResetPasswordToken(String token);
}
