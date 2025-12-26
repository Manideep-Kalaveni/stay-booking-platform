package com.manideep.staybooking.service;

import com.manideep.staybooking.dto.BookingRequestDTO;
import com.manideep.staybooking.dto.BookingResponseDTO;
import com.manideep.staybooking.dto.GuestDTO;

import java.util.List;

public interface BookingService {
    BookingResponseDTO initiateBooking(BookingRequestDTO bookingRequestDTO);

    BookingResponseDTO addGuests(Long bookingId, List<GuestDTO> guests);
}
