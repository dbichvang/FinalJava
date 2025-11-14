package com.tanlinh.shopease.services.impls;

import com.tanlinh.shopease.auth.entities.User;
import com.tanlinh.shopease.dto.AddressRequest;
import com.tanlinh.shopease.entities.Address;
import com.tanlinh.shopease.exceptions.ResourceNotFoundEx;
import com.tanlinh.shopease.repositories.AddressRepository;
import com.tanlinh.shopease.services.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.UUID;

@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AddressRepository addressRepository;

    @Override
    public Address createAddress(AddressRequest addressRequest, Principal principal){
        User user= (User) userDetailsService.loadUserByUsername(principal.getName());
        Address address = Address.builder()
                .name(addressRequest.getName())
                .street(addressRequest.getStreet())
                .city(addressRequest.getCity())
                .state(addressRequest.getState())
                .zipCode(addressRequest.getZipCode())
                .phoneNumber(addressRequest.getPhoneNumber())
                .user(user)
                .build();
        return addressRepository.save(address);
    }

    @Override
    public Page<Address> getAllAddressesByUser(Principal principal, Pageable pageable) {
        User user = (User) userDetailsService.loadUserByUsername(principal.getName());
        return addressRepository.findByUser(user, pageable);
    }
    @Override
    public Address getAddressById(UUID id, Principal principal) {
        User user = (User) userDetailsService.loadUserByUsername(principal.getName());
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundEx("Address not found with id: " + id));
        if (!address.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundEx("Address does not belong to user");
        }
        return address;
    }

    @Override
    public Address updateAddress(UUID id, AddressRequest addressRequest, Principal principal) {
        User user = (User) userDetailsService.loadUserByUsername(principal.getName());
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundEx("Address not found with id: " + id));
        if (!address.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundEx("Address does not belong to user");
        }
        address.setName(addressRequest.getName());
        address.setStreet(addressRequest.getStreet());
        address.setCity(addressRequest.getCity());
        address.setState(addressRequest.getState());
        address.setZipCode(addressRequest.getZipCode());
        address.setPhoneNumber(addressRequest.getPhoneNumber());
        return addressRepository.save(address);
    }

    @Override
    public void deleteAddress(UUID id) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundEx("Address not found with id: " + id));
        addressRepository.delete(address);
    }
}
