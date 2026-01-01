package com.manideep.staybooking.service;

import com.manideep.staybooking.entity.Booking;

public interface CheckoutService {
    String getCheckoutSession(Booking booking, String successUrl, String failureUrl);
}
