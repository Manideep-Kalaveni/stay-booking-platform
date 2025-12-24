package com.manideep.staybooking.service;

import com.manideep.staybooking.entity.Room;

public interface InventoryService {
    void initializeInventoryForRoom(Room room);
    void deleteInventoryForRoom(Room room);
}
