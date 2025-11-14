package com.tanlinh.shopease.controllers;

import com.tanlinh.shopease.dto.AddressRequest;
import com.tanlinh.shopease.entities.Address;
import com.tanlinh.shopease.services.AddressService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/address")
@CrossOrigin
public class AddressController {

    @Autowired
    private AddressService addressService;

    @PostMapping
    public ResponseEntity<Address> createAddress(@RequestBody AddressRequest addressRequest, Principal principal){
        Address address = addressService.createAddress(addressRequest,principal);
        return new ResponseEntity<>(address, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<Address>> getAllAddresses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String[] sort,
            @RequestParam(required = false) String search,
            Principal principal,
            HttpServletResponse response) {

        // Xử lý sắp xếp
        Sort.Direction direction = Sort.Direction.fromString(sort[1]);
        Sort sortBy = Sort.by(direction, sort[0]);
        Pageable pageable = PageRequest.of(page, size, sortBy);

        // Lấy danh sách địa chỉ với phân trang
        Page<Address> addressPage = addressService.getAllAddressesByUser(principal, pageable);

        // Thiết lập header Content-Range
        long start = addressPage.getPageable().getOffset();
        long end = start + addressPage.getNumberOfElements() - 1;
        long total = addressPage.getTotalElements();
        response.setHeader("Content-Range", String.format("items %d-%d/%d", start, end, total));

        return new ResponseEntity<>(addressPage.getContent(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Address> getAddressById(@PathVariable UUID id, Principal principal) {
        Address address = addressService.getAddressById(id, principal);
        return new ResponseEntity<>(address, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Address> updateAddress(
            @PathVariable UUID id,
            @RequestBody AddressRequest addressRequest,
            Principal principal) {
        Address updatedAddress = addressService.updateAddress(id, addressRequest, principal);
        return new ResponseEntity<>(updatedAddress, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAddress(@PathVariable UUID id) {
        addressService.deleteAddress(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
