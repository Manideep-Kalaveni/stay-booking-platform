package com.manideep.staybooking.service;

import com.manideep.staybooking.dto.BookingRequestDTO;
import com.manideep.staybooking.dto.BookingResponseDTO;
import com.manideep.staybooking.dto.GuestDTO;
import com.stripe.model.Event;

import java.util.List;

public interface BookingService {
    BookingResponseDTO initiateBooking(BookingRequestDTO bookingRequestDTO);

    BookingResponseDTO addGuests(Long bookingId, List<GuestDTO> guests);

    String initiatePayment(Long bookingId);

    void capturePayment(Event event);

    void cancelBooking(Long bookingId);

    String getBookingStatus(Long bookingId);
}
