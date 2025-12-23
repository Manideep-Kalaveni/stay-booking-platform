package com.manideep.staybooking.dto;

import com.manideep.staybooking.entity.Hotel;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class RoomDTO {
    private Long id;
    private String type;
    private String[] images;
    private String[] amenities;
    private Integer totalCount;
    private Integer capacity;
    private BigDecimal basePrice;
}
