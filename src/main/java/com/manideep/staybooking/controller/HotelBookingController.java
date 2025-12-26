package com.manideep.staybooking.controller;

import com.manideep.staybooking.dto.BookingRequestDTO;
import com.manideep.staybooking.dto.BookingResponseDTO;
import com.manideep.staybooking.dto.GuestDTO;
import com.manideep.staybooking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class HotelBookingController {

    private final BookingService bookingService;

    @PostMapping("/initiate")
    public ResponseEntity<BookingResponseDTO> initiateBooking(@RequestBody BookingRequestDTO bookingRequestDTO){
        return ResponseEntity.ok(bookingService.initiateBooking(bookingRequestDTO));
    }

    @PostMapping("/{bookingId}/guests")
    public ResponseEntity<BookingResponseDTO> addGuests(@PathVariable Long bookingId, @RequestBody List<GuestDTO> guests){
        return ResponseEntity.ok(bookingService.addGuests(bookingId,guests));
    }
}
