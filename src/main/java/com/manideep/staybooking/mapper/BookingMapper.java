package com.manideep.staybooking.mapper;

import com.manideep.staybooking.dto.BookingResponseDTO;
import com.manideep.staybooking.entity.Booking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BookingMapper {
    @Mapping(source = "id", target = "bookingId")
    BookingResponseDTO toDTO(Booking booking);
}
