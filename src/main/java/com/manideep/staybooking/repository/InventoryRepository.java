package com.manideep.staybooking.repository;

import com.manideep.staybooking.entity.Inventory;
import com.manideep.staybooking.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<Inventory,Long> {
    void deleteByRoom(Room room);
}
