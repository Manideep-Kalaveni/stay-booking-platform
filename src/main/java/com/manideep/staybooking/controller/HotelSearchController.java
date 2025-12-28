package com.manideep.staybooking.controller;

import com.manideep.staybooking.dto.HotelDTO;
import com.manideep.staybooking.dto.HotelInfoDTO;
import com.manideep.staybooking.dto.HotelMinPriceDTO;
import com.manideep.staybooking.dto.HotelSearchDTO;
import com.manideep.staybooking.service.HotelService;
import com.manideep.staybooking.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/hotels")
@RequiredArgsConstructor
public class HotelSearchController {

    private final InventoryService inventoryService;
    private final HotelService hotelService;

    @GetMapping("/search")
    public ResponseEntity<Page<HotelMinPriceDTO>> searchHotels(@RequestBody HotelSearchDTO hotelSearchDTO){
        return ResponseEntity.ok(inventoryService.searchHotels(hotelSearchDTO));
    }

    @GetMapping("/{hotelId}/info")
    public ResponseEntity<HotelInfoDTO> getHotelById(@PathVariable Long hotelId){
        return ResponseEntity.ok(hotelService.getHotelInfoById(hotelId));
    }
}
