package com.manideep.staybooking.strategy;

import com.manideep.staybooking.entity.Inventory;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class SurgePricingStrategy implements PricingStrategy{

    private final PricingStrategy wrappedPrice;

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        BigDecimal price = wrappedPrice.calculatePrice(inventory);
        return price.multiply(inventory.getSurgeFactor());
    }
}
