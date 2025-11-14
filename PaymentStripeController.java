package com.tanlinh.shopease.payment;

import com.tanlinh.shopease.services.StripeService;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController("stripePaymentController") // tên bean riêng
@RequestMapping("/api/payment/stripe")
public class PaymentStripeController {

    @Autowired
    private StripeService stripeService;

    // Tạo PaymentIntent cho Stripe
    @PostMapping("/create-payment-intent")
    public Map<String, Object> createPaymentIntent(@RequestBody Map<String, Object> data) throws StripeException {
        long amount = ((Number) data.get("amount")).longValue();
        String currency = (String) data.getOrDefault("currency", "usd");

        PaymentIntent paymentIntent = stripeService.createPaymentIntent(amount, currency);

        Map<String, Object> response = new HashMap<>();
        response.put("clientSecret", paymentIntent.getClientSecret());
        return response;
    }
}
