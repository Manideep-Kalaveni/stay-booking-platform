package com.manideep.staybooking.mapper;

import com.manideep.staybooking.dto.InventoryDTO;
import com.manideep.staybooking.entity.Inventory;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InventoryMapper {
    InventoryDTO toDTO(Inventory inventory);
}
