package com.manideep.staybooking.service.impl;

import com.manideep.staybooking.entity.Inventory;
import com.manideep.staybooking.entity.Room;
import com.manideep.staybooking.repository.InventoryRepository;
import com.manideep.staybooking.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;


    @Override
    public void initializeInventoryForRoom(Room room) {
        log.info("Initializing inventory for room with Id : {}", room.getId());
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusMonths(3);

        for( ; !today.isAfter(endDate) ; today = today.plusDays(1)){
            Inventory inventory = Inventory.builder()
                    .hotel(room.getHotel())
                    .room(room)
                    .bookedCount(0)
                    .city(room.getHotel().getCity())
                    .date(today)
                    .price(room.getBasePrice())
                    .surgeFactor(BigDecimal.ONE)
                    .closed(false)
                    .totalCount(room.getTotalCount())
                    .build();

            inventoryRepository.save(inventory);
        }
        log.info("Initialized inventory for room with Id : {}", room.getId());
    }

    @Override
    public void deleteInventoryForRoom(Room room) {
        log.info("Delete inventory for room with Id : {}", room.getId());
        inventoryRepository.deleteByRoom(room);
        log.info("Deleted inventory for room with Id : {}", room.getId());
    }
}
