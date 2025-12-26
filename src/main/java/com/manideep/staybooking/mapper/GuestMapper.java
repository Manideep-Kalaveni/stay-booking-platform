package com.manideep.staybooking.mapper;

import com.manideep.staybooking.dto.GuestDTO;
import com.manideep.staybooking.entity.Guest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GuestMapper {
    Guest toEntity(GuestDTO guest);
}
