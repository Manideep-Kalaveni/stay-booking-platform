package com.manideep.staybooking.dto;

import com.manideep.staybooking.entity.Hotel;
import lombok.Getter;
import lombok.Setter;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class HotelMinPriceDTO {
    private Long id;
    private Hotel hotel;
    private LocalDate date;
    private BigDecimal price;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
