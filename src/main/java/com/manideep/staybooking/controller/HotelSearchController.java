package com.manideep.staybooking.controller;

import com.manideep.staybooking.dto.HotelDTO;
import com.manideep.staybooking.dto.HotelSearchDTO;
import com.manideep.staybooking.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
public class HotelSearchController {

    private final InventoryService inventoryService;

    @GetMapping("/search")
    public ResponseEntity<Page<HotelDTO>> searchHotels(@RequestBody HotelSearchDTO hotelSearchDTO){
        return ResponseEntity.ok(inventoryService.searchHotels(hotelSearchDTO));
    }
}
