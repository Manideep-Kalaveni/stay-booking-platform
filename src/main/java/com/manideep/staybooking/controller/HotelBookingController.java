package com.manideep.staybooking.controller;

import com.manideep.staybooking.dto.BookingRequestDTO;
import com.manideep.staybooking.dto.BookingResponseDTO;
import com.manideep.staybooking.dto.GuestDTO;
import com.manideep.staybooking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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

    @PostMapping("/{bookingId}/payments")
    public ResponseEntity<Map<String,String>> initiatePayment(@PathVariable Long bookingId){
        String sessionUrl = bookingService.initiatePayment(bookingId);
        return ResponseEntity.ok(Map.of("sessionUrl",sessionUrl));
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long bookingId){
        bookingService.cancelBooking(bookingId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{bookingId}/status")
    public ResponseEntity<Map<String,String>> getBookingStatus(@PathVariable Long bookingId){
        String status = bookingService.getBookingStatus(bookingId);
        return ResponseEntity.ok(Map.of("Status", status));
    }
}
