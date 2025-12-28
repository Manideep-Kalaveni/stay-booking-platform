package com.manideep.staybooking.strategy;

import com.manideep.staybooking.entity.Inventory;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class OccupancyPricingStrategy implements PricingStrategy{

    private final PricingStrategy wrappedPrice;

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        BigDecimal price = wrappedPrice.calculatePrice(inventory);

        double occupancyRatio = (double) inventory.getBookedCount() / inventory.getTotalCount();

        if(occupancyRatio >= 0.8){
            price = price.multiply(BigDecimal.valueOf(1.2));
        }
        return price;
    }
}
