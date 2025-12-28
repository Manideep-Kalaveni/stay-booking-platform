package com.manideep.staybooking.repository;

import com.manideep.staybooking.dto.HotelMinPriceDTO;
import com.manideep.staybooking.entity.Hotel;
import com.manideep.staybooking.entity.HotelMinPrice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface HotelMinPriceRepository extends JpaRepository<HotelMinPrice,Long> {

    @Query(""" 
            SELECT com.manideep.staybooking.dto.HotelMinPriceDTO(I.hotel, AVG(I.price)) FROM HotelMinPrice I
            WHERE I.hotel.city = :city AND
            I.date BETWEEN :startDate AND :endDate AND
            I.hotel.active = true
            GROUP BY I.hotel
            """)
    Page<HotelMinPriceDTO> findHotelByAvailableInventory(
            @Param("city") String city,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount,
            @Param("dateCount") Long dateCount,
            Pageable pageable
    );

    Optional<HotelMinPrice> findByHotelAndDate(Hotel hotel, LocalDate date);
}
