package com.manideep.staybooking.service;

import com.manideep.staybooking.dto.HotelDTO;
import com.manideep.staybooking.dto.HotelSearchDTO;
import com.manideep.staybooking.entity.Room;
import org.springframework.data.domain.Page;

public interface InventoryService {
    void initializeInventoryForRoom(Room room);
    void deleteInventoryForRoom(Room room);
    Page<HotelDTO> searchHotels(HotelSearchDTO hotelSearchDTO);
}
