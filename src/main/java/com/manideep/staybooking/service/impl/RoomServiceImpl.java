package com.manideep.staybooking.service.impl;

import com.manideep.staybooking.dto.RoomDTO;
import com.manideep.staybooking.entity.Hotel;
import com.manideep.staybooking.entity.Room;
import com.manideep.staybooking.entity.User;
import com.manideep.staybooking.exception.ResourceNotFoundException;
import com.manideep.staybooking.mapper.RoomMapper;
import com.manideep.staybooking.repository.HotelRepository;
import com.manideep.staybooking.repository.RoomRepository;
import com.manideep.staybooking.service.InventoryService;
import com.manideep.staybooking.service.RoomService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.manideep.staybooking.util.AppUtils.getUser;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final RoomMapper roomMapper;
    private final InventoryService inventoryService;

    @Override
    public RoomDTO createRoom(Long hotelId, RoomDTO roomDTO) {
        log.info("Creating room with hotel Id : {}", hotelId);
        User user = getUser();
        Hotel hotel = validateHotel(hotelId);
        if(!user.equals(hotel.getUser())){
            throw new AccessDeniedException("You are not authorised to create room for this hotel :"+ hotelId);
        }
        Room room = roomMapper.toEntity(roomDTO);
        room.setHotel(hotel);
        room = roomRepository.save(room);

        if(hotel.getActive()){
            inventoryService.initializeInventoryForRoom(room);
        }

        log.info("Created room with room Id : {}", room.getId());
        return roomMapper.toDTO(room);
    }

    @Override
    public RoomDTO getRoomById(Long roomId) {
        log.info("Getting room with id : {}", roomId);
        Room room = validateRoom(roomId);
        return roomMapper.toDTO(room);
    }

    @Override
    public List<RoomDTO> getAllRoomsByHotel(Long hotelId) {
        log.info("Getting all rooms with hotel Id : {}", hotelId);
        Hotel hotel = validateHotel(hotelId);
        User user = getUser();
        if(!user.equals(hotel.getUser())){
            throw new AccessDeniedException("You are not authorised to view room for this hotel :"+ hotel.getId());
        }
        List<Room> rooms = hotel.getRooms();
        return rooms.stream()
                .map(roomMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public void deleteRoomById(Long roomId) {
        log.info("Deleting room with id : {}", roomId);
        Room room = validateRoom(roomId);
        User user = getUser();
        if(!user.equals(room.getHotel().getUser())){
            throw new AccessDeniedException("You are not authorised to delete room for this hotel :"+ room.getHotel().getId());
        }
        inventoryService.deleteInventoryForRoom(room);
        roomRepository.deleteById(roomId);
        log.info("Deleted room with id : {}", roomId);
    }

    @Override
    public RoomDTO updateRoomById(Long hotelId, Long roomId, RoomDTO roomDTO) {
        Hotel hotel = validateHotel(hotelId);

        User user = getUser();
        if(!user.equals(hotel.getUser())){
            throw new AccessDeniedException("You are not authorised to delete room for this hotel :"+ hotel.getId());
        }

        Room room = validateRoom(roomId);

        room = roomMapper.toEntity(roomDTO);
        room.setId(roomId);

        room = roomRepository.save(room);
        return roomMapper.toDTO(room);
    }

    private Room validateRoom(Long roomId){
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room Not Found with Id : "+ roomId));
    }

    private Hotel validateHotel(Long hotelId){
        return hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel Not Found with Id : "+ hotelId));
    }
}
