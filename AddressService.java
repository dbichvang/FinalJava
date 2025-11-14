package com.tanlinh.shopease.services;

import com.tanlinh.shopease.dto.AddressRequest;
import com.tanlinh.shopease.entities.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.security.Principal;
import java.util.UUID;

public interface AddressService {

    Address createAddress(AddressRequest addressRequest, Principal principal);

    Page<Address> getAllAddressesByUser(Principal principal, Pageable pageable);

    Address getAddressById(UUID id, Principal principal);

    Address updateAddress(UUID id, AddressRequest addressRequest, Principal principal);

    void deleteAddress(UUID id);
}