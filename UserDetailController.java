package com.tanlinh.shopease.auth.controllers;

import com.tanlinh.shopease.auth.dto.UserDetailsDto;
import com.tanlinh.shopease.auth.entities.User;
import com.tanlinh.shopease.auth.repositories.UserDetailRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@CrossOrigin
@RequestMapping("/api/user")
public class UserDetailController {
    @Autowired
    UserDetailRepository userDetailRepository;
    @Autowired
    private UserDetailsService userDetailsService;

    @GetMapping("/profile")
    public ResponseEntity<UserDetailsDto> getUserProfile(Principal principal){
        User user = (User) userDetailsService.loadUserByUsername(principal.getName());

        if(null == user){
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        UserDetailsDto userDetailsDto = UserDetailsDto.builder()
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .id(user.getId())
                .addressList(user.getAddressList())
                .authorityList(user.getAuthorities().toArray()).build();

        return new ResponseEntity<>(userDetailsDto, HttpStatus.OK);

    }

    @GetMapping()
    public ResponseEntity<List<UserDetailsDto>> getAllUsersDetails(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "email,asc") String[] sort,
            HttpServletResponse response) {
        // Xử lý sắp xếp
        Sort.Direction direction = Sort.Direction.fromString(sort[1]);
        Sort sortBy = Sort.by(direction, sort[0]);
        Pageable pageable = PageRequest.of(page, size, sortBy);

        // Lấy danh sách users với phân trang
        Page<User> userPage = userDetailRepository.findAll(pageable);

        // Chuyển đổi sang DTO
        List<UserDetailsDto> userDetailsDtos = userPage.getContent().stream()
                .map(user -> UserDetailsDto.builder()
                        .id(user.getId())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .email(user.getEmail())
                        .addressList(user.getAddressList())
                        .authorityList(user.getAuthorities().toArray())
                        .build())
                .collect(Collectors.toList());

        // Thiết lập header Content-Range
        long start = userPage.getPageable().getOffset();
        long end = start + userPage.getNumberOfElements() - 1;
        long total = userPage.getTotalElements();
        response.setHeader("Content-Range", String.format("items %d-%d/%d", start, end, total));

        return new ResponseEntity<>(userDetailsDtos, HttpStatus.OK);
    }
}