package com.manideep.staybooking.mapper;

import com.manideep.staybooking.dto.HotelDTO;
import com.manideep.staybooking.entity.Hotel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface HotelMapper {
    @Mapping(target = "active", ignore = true)
    Hotel toEntity(HotelDTO hotelDTO);
    HotelDTO toDTO(Hotel hotel);
    void updateHotelFromDTO(HotelDTO hotelDTO, @MappingTarget Hotel hotel);
}
