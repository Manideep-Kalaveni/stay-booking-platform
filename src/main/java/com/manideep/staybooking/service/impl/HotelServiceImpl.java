package com.manideep.staybooking.service.impl;

import com.manideep.staybooking.dto.HotelDTO;
import com.manideep.staybooking.dto.HotelInfoDTO;
import com.manideep.staybooking.dto.RoomDTO;
import com.manideep.staybooking.entity.Hotel;
import com.manideep.staybooking.entity.Room;
import com.manideep.staybooking.exception.ResourceNotFoundException;
import com.manideep.staybooking.mapper.HotelMapper;
import com.manideep.staybooking.mapper.RoomMapper;
import com.manideep.staybooking.repository.HotelRepository;
import com.manideep.staybooking.repository.RoomRepository;
import com.manideep.staybooking.service.HotelService;
import com.manideep.staybooking.service.InventoryService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final HotelMapper hotelMapper;
    private final InventoryService inventoryService;
    private final RoomRepository roomRepository;
    private final RoomMapper roomMapper;

    @Override
    public HotelDTO createHotel(HotelDTO hotelDTO) {
        log.info("Creating a hotel with name : {}", hotelDTO.getName());
        Hotel hotel = hotelMapper.toEntity(hotelDTO);
        hotel = hotelRepository.save(hotel);
        log.info("Created a hotel with Id : {}", hotel.getId());
        return hotelMapper.toDTO(hotel);
    }

    @Override
    public HotelDTO getHotelById(Long hotelId) {
        log.info("Getting a hotel by Id : {}", hotelId);
        Hotel hotel =  validateHotel(hotelId);
        return hotelMapper.toDTO(hotel);
    }

    @Override
    public HotelDTO updateHotelById(Long hotelId, HotelDTO hotelDTO) {
        log.info("Updating a hotel by Id : {}", hotelId);
        Hotel hotel = validateHotel(hotelId);
        hotelMapper.updateHotelFromDTO(hotelDTO,hotel);
        hotel = hotelRepository.save(hotel);
        return hotelMapper.toDTO(hotel);
    }

    @Override
    @Transactional
    public void deleteHotelById(Long hotelId) {
        log.info("Deleting a hotel by Id : {}", hotelId);
        Hotel hotel = validateHotel(hotelId);

        // Delete inventory for 3 months
        for(Room room : hotel.getRooms()){
            inventoryService.deleteInventoryForRoom(room);
            roomRepository.deleteById(room.getId());
        }
        hotelRepository.deleteById(hotelId);
    }

    @Override
    public void activateHotel(Long hotelId) {
        log.info("Making a hotel active with Id : {}", hotelId);
        Hotel hotel = validateHotel(hotelId);
        hotel.setActive(true);
        hotelRepository.save(hotel);

        // Initialize inventory for 3 months
        for(Room room : hotel.getRooms()){
            inventoryService.initializeInventoryForRoom(room);
        }
    }

    @Override
    public HotelInfoDTO getHotelInfoById(Long hotelId) {
        Hotel hotel = validateHotel(hotelId);

        HotelDTO hotelDTO = hotelMapper.toDTO(hotel);
        List<RoomDTO> rooms = hotel.getRooms().stream()
                .map(roomMapper::toDTO)
                .toList();

        return new HotelInfoDTO(hotelDTO,rooms);
    }

    private Hotel validateHotel(Long hotelId){
        return hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel Not Found with Id : "+ hotelId));
    }
}
