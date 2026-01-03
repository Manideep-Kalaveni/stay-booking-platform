package com.manideep.staybooking.service.impl;

import com.manideep.staybooking.dto.HotelMinPriceDTO;
import com.manideep.staybooking.dto.HotelSearchDTO;
import com.manideep.staybooking.dto.InventoryDTO;
import com.manideep.staybooking.dto.InventoryRequestDTO;
import com.manideep.staybooking.entity.Inventory;
import com.manideep.staybooking.entity.Room;
import com.manideep.staybooking.entity.User;
import com.manideep.staybooking.exception.ResourceNotFoundException;
import com.manideep.staybooking.mapper.HotelMapper;
import com.manideep.staybooking.mapper.InventoryMapper;
import com.manideep.staybooking.repository.HotelMinPriceRepository;
import com.manideep.staybooking.repository.InventoryRepository;
import com.manideep.staybooking.repository.RoomRepository;
import com.manideep.staybooking.service.InventoryService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static com.manideep.staybooking.util.AppUtils.getUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final HotelMapper hotelMapper;
    private final HotelMinPriceRepository hotelMinPriceRepository;
    private final RoomRepository roomRepository;
    private final InventoryMapper inventoryMapper;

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
                    .reservedCount(0)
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

    @Override
    public Page<HotelMinPriceDTO> searchHotels(HotelSearchDTO hotelSearchDTO) {
        log.info("Searching Hotels in the city : {}", hotelSearchDTO.getCity());
        Pageable pageable = PageRequest.of(hotelSearchDTO.getPage(), hotelSearchDTO.getSize());
        Long noOfDays = ChronoUnit.DAYS.between(hotelSearchDTO.getStartDate(), hotelSearchDTO.getEndDate()) + 1;

        Page<HotelMinPriceDTO> hotelsPage =  hotelMinPriceRepository.findHotelByAvailableInventory(hotelSearchDTO.getCity(), hotelSearchDTO.getStartDate(),hotelSearchDTO.getEndDate(), hotelSearchDTO.getRoomsCount(),noOfDays,pageable);
        log.info("Searched Hotels in the city  : {}", hotelSearchDTO.getCity());
        return hotelsPage;
    }

    @Override
    public List<InventoryDTO> getAllInventoriesByRoom(Long roomId) {
        log.info("Searching all the inventories by room id : {}",roomId);
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id : "+ roomId));

        User user = getUser();

        if(!room.getHotel().getUser().equals(user)){
            throw new AccessDeniedException("Room doesn't belong to you with id : "+ roomId);
        }

        List<Inventory> inventoryList = inventoryRepository.findByRoomOrderByDate(room);
        return inventoryList.stream()
                .map(inventoryMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public void updateInventoryByRoom(Long roomId, InventoryRequestDTO inventoryRequestDTO) {
        log.info("updating all the inventories by room id : {} and start date : {} and end date : {}",roomId,inventoryRequestDTO.getStartDate(),inventoryRequestDTO.getEndDate());
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id : "+ roomId));

        User user = getUser();

        if(!room.getHotel().getUser().equals(user)){
            throw new AccessDeniedException("Room doesn't belong to you with id : "+ roomId);
        }

        inventoryRepository.lockAvailableInventory(roomId,inventoryRequestDTO.getStartDate(),inventoryRequestDTO.getEndDate());

        inventoryRepository.updateInventory(roomId,inventoryRequestDTO.getStartDate(),inventoryRequestDTO.getEndDate(),inventoryRequestDTO.getSurgeFactor(),inventoryRequestDTO.getClosed());
    }
}
