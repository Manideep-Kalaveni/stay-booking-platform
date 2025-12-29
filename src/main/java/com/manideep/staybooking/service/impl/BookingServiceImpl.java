package com.manideep.staybooking.service.impl;

import com.manideep.staybooking.dto.BookingRequestDTO;
import com.manideep.staybooking.dto.BookingResponseDTO;
import com.manideep.staybooking.dto.GuestDTO;
import com.manideep.staybooking.entity.*;
import com.manideep.staybooking.entity.enums.BookingStatus;
import com.manideep.staybooking.exception.ResourceNotFoundException;
import com.manideep.staybooking.mapper.BookingMapper;
import com.manideep.staybooking.mapper.GuestMapper;
import com.manideep.staybooking.repository.*;
import com.manideep.staybooking.service.BookingService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final InventoryRepository inventoryRepository;
    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;
    private final GuestMapper guestMapper;
    private final GuestRepository guestRepository;

    @Override
    @Transactional
    public BookingResponseDTO initiateBooking(BookingRequestDTO bookingRequestDTO) {

        Hotel hotel = hotelRepository.findById(bookingRequestDTO.getHotelId())
                .orElseThrow(() -> new ResourceNotFoundException("Hotel Not Found with Id : "+ bookingRequestDTO.getHotelId()));

        Room room = roomRepository.findById(bookingRequestDTO.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room Not Found with Id : "+ bookingRequestDTO.getRoomId()));

        List<Inventory> inventories = inventoryRepository.findAndLockAvailableInventory(bookingRequestDTO.getRoomId(), bookingRequestDTO.getCheckInDate(), bookingRequestDTO.getCheckOutDate(), bookingRequestDTO.getRoomsCount());
        long daysCount = ChronoUnit.DAYS.between(bookingRequestDTO.getCheckInDate(),bookingRequestDTO.getCheckOutDate()) + 1;

        if(inventories.size() != daysCount){
            throw new IllegalStateException("Room is not available");
        }

        // Update the booked count
        for(Inventory inventory : inventories){
            inventory.setBookedCount(inventory.getBookedCount() + bookingRequestDTO.getRoomsCount());
        }

        inventoryRepository.saveAll(inventories);

        // Fetching user from security context holder
        User user = getUser();

        // Create Booking

        Booking booking = Booking.builder()
                .bookingStatus(BookingStatus.RESERVED)
                .hotel(hotel)
                .room(room)
                .user(user)
                .checkInDate(bookingRequestDTO.getCheckInDate())
                .checkOutDate(bookingRequestDTO.getCheckOutDate())
                .roomsCount(bookingRequestDTO.getRoomsCount())
                .amount(BigDecimal.TEN)
                .build();

        booking = bookingRepository.save(booking);
        return bookingMapper.toDTO(booking);
    }

    @Override
    @Transactional
    public BookingResponseDTO addGuests(Long bookingId, List<GuestDTO> guests) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking Not Found with Id : "+ bookingId));

        if(isBookingExpired(booking)){
            throw new IllegalStateException("Booking Expired");
        }

        User user = getUser();

        if(!user.equals(booking.getUser())){
            throw new AccessDeniedException("Booking doesn't belong to this user with id :" + user.getId());
        }

        // Adding guests for the booking for a particular user
        for(GuestDTO guest : guests){
            Guest currentGuest = guestMapper.toEntity(guest);
            currentGuest.setUser(user);
            currentGuest = guestRepository.save(currentGuest);
            booking.getGuests().add(currentGuest);
        }
        booking = bookingRepository.save(booking);
        return bookingMapper.toDTO(booking);
    }

    private User getUser(){
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    private boolean isBookingExpired(Booking booking){
        return booking.getCreatedAt().plusMinutes(10).isBefore(LocalDateTime.now());
    }
}
