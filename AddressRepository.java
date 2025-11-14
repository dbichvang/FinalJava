package com.tanlinh.shopease.repositories;

import com.tanlinh.shopease.auth.entities.User;
import com.tanlinh.shopease.entities.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AddressRepository extends JpaRepository<Address, UUID> {
    Page<Address> findByUser(User user, Pageable pageable);
}
