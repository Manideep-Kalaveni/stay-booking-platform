package com.manideep.staybooking.service.impl;

import com.manideep.staybooking.dto.HotelDTO;
import com.manideep.staybooking.dto.HotelInfoDTO;
import com.manideep.staybooking.dto.RoomDTO;
import com.manideep.staybooking.entity.Hotel;
import com.manideep.staybooking.entity.Room;
import com.manideep.staybooking.entity.User;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.manideep.staybooking.util.AppUtils.getUser;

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
        User user = getUser();
        Hotel hotel = hotelMapper.toEntity(hotelDTO);
        hotel.setUser(user);
        hotel = hotelRepository.save(hotel);
        log.info("Created a hotel with Id : {}", hotel.getId());
        return hotelMapper.toDTO(hotel);
    }

    @Override
    public HotelDTO getHotelById(Long hotelId) {
        log.info("Getting a hotel by Id : {}", hotelId);
        User user = getUser();
        Hotel hotel =  validateHotel(hotelId);
        if(!user.equals(hotel.getUser())){
            throw new AccessDeniedException("You are not authorised to view the hotel with id "+ hotelId);
        }
        return hotelMapper.toDTO(hotel);
    }

    @Override
    public HotelDTO updateHotelById(Long hotelId, HotelDTO hotelDTO) {
        log.info("Updating a hotel by Id : {}", hotelId);
        User user = getUser();
        Hotel hotel = validateHotel(hotelId);
        if(!user.equals(hotel.getUser())){
            throw new AccessDeniedException("You are not authorised to update the hotel with id "+ hotelId);
        }
        hotelMapper.updateHotelFromDTO(hotelDTO,hotel);
        hotel = hotelRepository.save(hotel);
        return hotelMapper.toDTO(hotel);
    }

    @Override
    @Transactional
    public void deleteHotelById(Long hotelId) {
        log.info("Deleting a hotel by Id : {}", hotelId);
        User user = getUser();
        Hotel hotel = validateHotel(hotelId);
        if(!user.equals(hotel.getUser())){
            throw new AccessDeniedException("You are not authorised to update the hotel with id "+ hotelId);
        }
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
        User user = getUser();
        Hotel hotel = validateHotel(hotelId);
        if(!user.equals(hotel.getUser())){
            throw new AccessDeniedException("You are not authorised to activate the hotel with id "+ hotelId);
        }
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

    @Override
    public List<HotelDTO> getAllHotels() {
        User user = getUser();
        return hotelRepository.findByUser(user)
                .stream()
                .map(hotelMapper::toDTO)
                .toList();
    }

    private Hotel validateHotel(Long hotelId){
        return hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel Not Found with Id : "+ hotelId));
    }

}
