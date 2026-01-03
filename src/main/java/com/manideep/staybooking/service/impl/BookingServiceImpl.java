package com.manideep.staybooking.service.impl;

import com.manideep.staybooking.dto.BookingRequestDTO;
import com.manideep.staybooking.dto.BookingResponseDTO;
import com.manideep.staybooking.dto.GuestDTO;
import com.manideep.staybooking.dto.HotelReportDTO;
import com.manideep.staybooking.entity.*;
import com.manideep.staybooking.entity.enums.BookingStatus;
import com.manideep.staybooking.exception.ResourceNotFoundException;
import com.manideep.staybooking.mapper.BookingMapper;
import com.manideep.staybooking.mapper.GuestMapper;
import com.manideep.staybooking.repository.*;
import com.manideep.staybooking.service.BookingService;
import com.manideep.staybooking.service.CheckoutService;
import com.manideep.staybooking.strategy.PricingService;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.RefundCreateParams;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static com.manideep.staybooking.util.AppUtils.getUser;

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
    private final CheckoutService checkoutService;
    private final PricingService pricingService;

    @Value("${frontend.url}")
    private String frontendUrl;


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
        inventoryRepository.initBooking(bookingRequestDTO.getRoomId(), bookingRequestDTO.getCheckInDate(),bookingRequestDTO.getCheckOutDate(), bookingRequestDTO.getRoomsCount());

        // Dynamic Pricing
        BigDecimal priceForOneRoom = pricingService.calculateTotalPrice(inventories);
        BigDecimal totalPrice = priceForOneRoom.multiply(BigDecimal.valueOf(bookingRequestDTO.getRoomsCount()));
        // Create Booking

        Booking booking = Booking.builder()
                .bookingStatus(BookingStatus.RESERVED)
                .hotel(hotel)
                .room(room)
                .user(getUser())
                .checkInDate(bookingRequestDTO.getCheckInDate())
                .checkOutDate(bookingRequestDTO.getCheckOutDate())
                .roomsCount(bookingRequestDTO.getRoomsCount())
                .amount(totalPrice)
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

    @Override
    @Transactional
    public String initiatePayment(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking Not Found with Id : "+ bookingId));

        if(isBookingExpired(booking)){
            throw new IllegalStateException("Booking Expired");
        }

        User user = getUser();

        if(!user.equals(booking.getUser())){
            throw new AccessDeniedException("Booking doesn't belong to this user with id :" + user.getId());
        }

        String sessionUrl = checkoutService.getCheckoutSession(booking,frontendUrl+"/payments/success",frontendUrl+"/payments/failure");

        booking.setBookingStatus(BookingStatus.PAYMENT_PENDING);
        bookingRepository.save(booking);

        return sessionUrl;
    }

    @Override
    @Transactional
    public void capturePayment(Event event) {
        if(event.getType().equals("checkout.session.completed")){
            Session session = (Session) event.getDataObjectDeserializer().getObject().orElse(null);
            if(session != null){
                String sessionId = session.getId();
                Booking booking = bookingRepository.findBySessionUrl(sessionId)
                        .orElseThrow(() -> new ResourceNotFoundException("Session Not Found with id : "+ sessionId));
                booking.setBookingStatus(BookingStatus.CONFIRMED);
                bookingRepository.save(booking);

                inventoryRepository.findAndLockReservedInventory(booking.getRoom().getId(),booking.getCheckInDate(),booking.getCheckOutDate(), booking.getRoomsCount());

                inventoryRepository.confirmBooking(booking.getRoom().getId(),booking.getCheckInDate(),booking.getCheckOutDate(), booking.getRoomsCount());

                log.info("Successfully handled the payment of booking id : {}",booking.getId());
            }
        }
        else{
            log.warn("Unhandled event type");
        }
    }

    @Override
    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking Not Found with Id : "+ bookingId));

        User user = getUser();

        if(!user.equals(booking.getUser())){
            throw new AccessDeniedException("Booking doesn't belong to this user with id :" + user.getId());
        }

        if(!booking.getBookingStatus().equals(BookingStatus.CONFIRMED)){
            throw new IllegalStateException("Only confirmed booking can be cancelled");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        inventoryRepository.findAndLockReservedInventory(booking.getRoom().getId(),booking.getCheckInDate(),booking.getCheckOutDate(), booking.getRoomsCount());

        inventoryRepository.cancelBooking(booking.getRoom().getId(),booking.getCheckInDate(),booking.getCheckOutDate(), booking.getRoomsCount());

        // Refund the money
        try{
            Session session = Session.retrieve(booking.getSessionUrl());
            RefundCreateParams refundParams = RefundCreateParams.builder()
                    .setPaymentIntent(session.getPaymentIntent())
                    .build();

            Refund.create(refundParams);
        }
        catch (StripeException e){
            throw new RuntimeException(e);
        }

    }

    @Override
    public String getBookingStatus(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking Not Found with Id : "+ bookingId));

        User user = getUser();

        if(!user.equals(booking.getUser())){
            throw new AccessDeniedException("Booking doesn't belong to this user with id :" + user.getId());
        }

        return booking.getBookingStatus().name();
    }

    @Override
    public List<BookingResponseDTO> getAllBookingsForHotel(Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel Not Found with Id : "+ hotelId));

        User user = getUser();

        if(!user.equals(hotel.getUser())){
            throw new AccessDeniedException("Booking doesn't belong to this user with id :" + user.getId());
        }

        return bookingRepository.findByHotel(hotel)
                .stream()
                .map(bookingMapper::toDTO)
                .toList();
    }

    @Override
    public HotelReportDTO getHotelReport(Long hotelId, LocalDate startDate, LocalDate endDate) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel Not Found with Id : "+ hotelId));

        User user = getUser();

        if(!user.equals(hotel.getUser())){
            throw new AccessDeniedException("Booking doesn't belong to this user with id :" + user.getId());
        }

        if(startDate == null){
            startDate = LocalDate.now().minusMonths(1);
        }

        if(endDate == null){
            endDate = LocalDate.now();
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        List<Booking> bookings = bookingRepository.findByHotelAndCreatedAtBetween(hotel,startDateTime,endDateTime);

        Long bookingsCount = bookings.stream()
                .filter(booking -> booking.getBookingStatus().equals(BookingStatus.CONFIRMED))
                .count();

        BigDecimal totalRevenue = bookings.stream()
                .filter(booking -> booking.getBookingStatus().equals(BookingStatus.CONFIRMED))
                .map(Booking::getAmount)
                .reduce(BigDecimal.ZERO,BigDecimal::add);

        BigDecimal averageRevenue = bookingsCount == 0 ?BigDecimal.ZERO : totalRevenue.divide(BigDecimal.valueOf(bookingsCount), RoundingMode.HALF_UP);

        return new HotelReportDTO(bookingsCount,totalRevenue,averageRevenue);
    }

    @Override
    public List<BookingResponseDTO> getAllBookingsByUser() {
        User user = getUser();
        return bookingRepository.findByUser(user)
                .stream()
                .map(bookingMapper::toDTO)
                .toList();
    }

    private boolean isBookingExpired(Booking booking){
        return booking.getCreatedAt().plusMinutes(10).isBefore(LocalDateTime.now());
    }
}
