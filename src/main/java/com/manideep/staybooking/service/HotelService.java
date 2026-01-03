package com.manideep.staybooking.service;

import com.manideep.staybooking.dto.HotelDTO;
import com.manideep.staybooking.dto.HotelInfoDTO;
import org.jspecify.annotations.Nullable;

import java.util.List;

public interface HotelService {
    HotelDTO createHotel(HotelDTO hotelDTO);
    HotelDTO getHotelById(Long hotelId);
    HotelDTO updateHotelById(Long hotelId, HotelDTO hotelDTO);
    void deleteHotelById(Long hotelId);
    void activateHotel(Long hotelId);
    HotelInfoDTO getHotelInfoById(Long hotelId);
    List<HotelDTO> getAllHotels();
}
