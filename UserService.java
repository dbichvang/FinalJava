package com.tanlinh.shopease.services;
import com.tanlinh.shopease.auth.entities.User;
public interface UserService {
    User findByEmail(String email);
    void updatePassword(User user, String newPassword);
}
