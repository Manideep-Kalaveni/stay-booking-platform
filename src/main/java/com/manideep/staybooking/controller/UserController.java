package com.manideep.staybooking.controller;

import com.manideep.staybooking.dto.BookingResponseDTO;
import com.manideep.staybooking.dto.UserProfileRequestDTO;
import com.manideep.staybooking.dto.UserResponseDTO;
import com.manideep.staybooking.service.BookingService;
import com.manideep.staybooking.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final BookingService bookingService;

    @PatchMapping
    public ResponseEntity<Void> updateUserInfo(@RequestBody UserProfileRequestDTO userProfileRequestDTO){
        userService.updateUserInfo(userProfileRequestDTO);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponseDTO>> getAllBookingsByUser(){
        return ResponseEntity.ok(bookingService.getAllBookingsByUser());
    }

    @GetMapping
    public ResponseEntity<UserResponseDTO> getUserInfo(){
        return ResponseEntity.ok(userService.getUserInfo());
    }
}
