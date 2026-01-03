package com.manideep.staybooking.repository;

import com.manideep.staybooking.entity.Hotel;
import com.manideep.staybooking.entity.Inventory;
import com.manideep.staybooking.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory,Long> {
    void deleteByRoom(Room room);

    @Query(""" 
            SELECT I.hotel FROM Inventory I
            WHERE I.city = :city AND
            I.date BETWEEN :startDate AND :endDate AND
            (I.totalCount - I.bookedCount - I.reservedCount) >= :roomsCount AND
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

    @Query("""
            SELECT I FROM Inventory I
            WHERE I.room.id = :roomId
            AND I.date BETWEEN :startDate AND :endDate AND
            (I.totalCount - I.bookedCount - I.reservedCount) >= :roomsCount AND
            I.closed = false
            """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> findAndLockAvailableInventory(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount
    );

    @Query("""
            SELECT I FROM Inventory I
            WHERE I.room.id = :roomId
            AND I.date BETWEEN :startDate AND :endDate AND
            (I.totalCount - I.bookedCount) >= :roomsCount AND
            I.closed = false
            """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> findAndLockReservedInventory(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount
    );

    @Modifying
    @Query("""
            UPDATE Inventory I
            SET I.reservedCount = I.reservedCount - :roomsCount,
            I.bookedCount = I.bookedCount + :roomsCount
            WHERE I.room.id = :roomId
            AND I.date BETWEEN :startDate AND :endDate
            AND (I.totalCount - I.bookedCount) >= :roomsCount
            AND I.reservedCount >= :roomsCount
            AND I.closed = false
            """)
    void confirmBooking( @Param("roomId") Long roomId,
                         @Param("startDate") LocalDate startDate,
                         @Param("endDate") LocalDate endDate,
                         @Param("roomsCount") Integer roomsCount);

    List<Inventory> findByHotelAndDateBetween(Hotel hotel, LocalDate startDate, LocalDate endDate);

    @Modifying
    @Query("""
            UPDATE Inventory I
            SET I.bookedCount = I.bookedCount - :roomsCount
            WHERE I.room.id = :roomId
            AND I.date BETWEEN :checkInDate AND :checkOutDate
            AND (I.totalCount - I.bookedCount) >= :roomsCount
            AND I.closed = false
            """)
    void cancelBooking( @Param("roomId") Long roomId,
                        @Param("checkInDate") LocalDate checkInDate,
                        @Param("checkOutDate") LocalDate checkOutDate,
                        @Param("roomsCount") Integer roomsCount);

    @Modifying
    @Query("""
            UPDATE Inventory I
            SET I.reservedCount = I.bookedCount + :roomsCount
            WHERE I.room.id = :roomId
            AND I.date BETWEEN :checkInDate AND :checkOutDate
            AND (I.totalCount - I.bookedCount - I.reservedCount) >= :roomsCount
            AND I.closed = false
            """)
    void initBooking(@Param("roomId") Long roomId,
                     @Param("checkInDate") LocalDate checkInDate,
                     @Param("checkOutDate") LocalDate checkOutDate,
                     @Param("roomsCount") Integer roomsCount);

    List<Inventory> findByRoomOrderByDate(Room room);

    @Query("""
            SELECT I FROM Inventory I
            WHERE I.room.id = :roomId
            AND I.date BETWEEN :startDate AND :endDate
            """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> lockAvailableInventory(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Modifying
    @Query("""
            UPDATE Inventory I
            SET I.surgeFactor = :surgeFactor , I.closed = :closed
            WHERE I.room.id = :roomId
            AND I.date BETWEEN :startDate AND :endDate
            """)
    void updateInventory(@Param("roomId") Long roomId,
                         @Param("startDate") LocalDate startDate,
                         @Param("endDate") LocalDate endDate,
                         @Param("surgeFactor") BigDecimal surgeFactor,
                         @Param("closed") Boolean closed);

}
