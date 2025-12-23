package com.manideep.staybooking.service;

import com.manideep.staybooking.dto.HotelDTO;

public interface HotelService {
    HotelDTO createHotel(HotelDTO hotelDTO);
    HotelDTO getHotelById(Long hotelId);
    HotelDTO updateHotelById(Long hotelId, HotelDTO hotelDTO);
    void deleteHotelById(Long hotelId);
    void activateHotel(Long hotelId);
}
