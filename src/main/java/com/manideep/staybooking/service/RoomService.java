package com.manideep.staybooking.service;

import com.manideep.staybooking.dto.RoomDTO;

import java.util.List;

public interface RoomService {
    RoomDTO createRoom(Long hotelId, RoomDTO roomDTO);
    RoomDTO getRoomById(Long roomId);
    List<RoomDTO> getAllRoomsByHotel(Long hotelId);
    void deleteRoomById(Long roomId);
    RoomDTO updateRoomById(Long hotelId, Long roomId, RoomDTO roomDTO);
}
