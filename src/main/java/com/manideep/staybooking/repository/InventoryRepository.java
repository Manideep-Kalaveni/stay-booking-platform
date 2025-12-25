package com.manideep.staybooking.repository;

import com.manideep.staybooking.entity.Hotel;
import com.manideep.staybooking.entity.Inventory;
import com.manideep.staybooking.entity.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface InventoryRepository extends JpaRepository<Inventory,Long> {
    void deleteByRoom(Room room);

    @Query(""" 
            SELECT I.hotel FROM Inventory I
            WHERE I.city = :city AND
            I.date BETWEEN :startDate AND :endDate AND
            (I.totalCount - I.bookedCount) >= :roomsCount AND
            I.closed = false
            GROUP BY I.hotel, I.room
            HAVING COUNT(I.date) = :dateCount
            """)
    Page<Hotel> findHotelByAvailableInventory(
            @Param("city") String city,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount,
            @Param("dateCount") Long dateCount,
            Pageable pageable
    );
}
