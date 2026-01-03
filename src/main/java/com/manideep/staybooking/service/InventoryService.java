package com.manideep.staybooking.service;

import com.manideep.staybooking.dto.HotelMinPriceDTO;
import com.manideep.staybooking.dto.HotelSearchDTO;
import com.manideep.staybooking.dto.InventoryDTO;
import com.manideep.staybooking.dto.InventoryRequestDTO;
import com.manideep.staybooking.entity.Room;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;

import java.util.List;

public interface InventoryService {
    void initializeInventoryForRoom(Room room);
    void deleteInventoryForRoom(Room room);
    Page<HotelMinPriceDTO> searchHotels(HotelSearchDTO hotelSearchDTO);
    List<InventoryDTO> getAllInventoriesByRoom(Long roomId);
    void updateInventoryByRoom(Long roomId, InventoryRequestDTO inventoryRequestDTO);
}
