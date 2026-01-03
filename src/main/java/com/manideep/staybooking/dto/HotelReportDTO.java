package com.manideep.staybooking.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HotelReportDTO {
    private Long bookings;
    private BigDecimal revenue;
    private BigDecimal averageRevenue;
}
