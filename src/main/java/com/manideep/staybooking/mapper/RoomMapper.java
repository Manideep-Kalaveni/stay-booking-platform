package com.manideep.staybooking.mapper;

import com.manideep.staybooking.dto.RoomDTO;
import com.manideep.staybooking.entity.Room;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RoomMapper {
    RoomDTO toDTO(Room room);
    Room toEntity(RoomDTO roomDTO);
}
