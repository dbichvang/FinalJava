package com.tanlinh.shopease.auth.services;

import com.tanlinh.shopease.auth.repositories.UserDetailRepository;
import com.tanlinh.shopease.auth.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailService implements UserDetailsService {
    @Autowired
    private UserDetailRepository userDetailRepository;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userDetailRepository.findByEmail(username);
        if(null == user){
           throw new UsernameNotFoundException("User Not Found with userName " + username);
        }
        return user;
    }
}
