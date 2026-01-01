package com.manideep.staybooking.config;

import com.stripe.Stripe;
import org.springframework.beans.factory.annotation.Value;

public class StripeConfig {

    public StripeConfig(@Value("${stripe.secret.key}") String stripeSecretKey){
        Stripe.apiKey = stripeSecretKey;
    }
}
