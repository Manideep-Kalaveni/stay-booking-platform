package com.manideep.staybooking.dto;

import com.manideep.staybooking.entity.HotelContactInfo;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HotelDTO {
    private Long id;
    private String city;
    private String name;
    private String[] images;
    private String[] amenities;
    private HotelContactInfo contactInfo;
    private Boolean active;
}
