package com.manideep.staybooking.controller;

import com.manideep.staybooking.dto.InventoryDTO;
import com.manideep.staybooking.dto.InventoryRequestDTO;
import com.manideep.staybooking.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/rooms/{roomId}")
    public ResponseEntity<List<InventoryDTO>> getAllInventoriesByRoom(@PathVariable Long roomId){
        return ResponseEntity.ok(inventoryService.getAllInventoriesByRoom(roomId));
    }

    @PatchMapping("/rooms/{roomId}")
    public ResponseEntity<Void> updateInventoryByRoom(@PathVariable Long roomId, @RequestBody InventoryRequestDTO inventoryRequestDTO){
        inventoryService.updateInventoryByRoom(roomId,inventoryRequestDTO);
        return ResponseEntity.noContent().build();
    }
}
