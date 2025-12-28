package com.manideep.staybooking.strategy;

import com.manideep.staybooking.entity.Inventory;

import java.math.BigDecimal;

public interface PricingStrategy {
    BigDecimal calculatePrice(Inventory inventory);
}
