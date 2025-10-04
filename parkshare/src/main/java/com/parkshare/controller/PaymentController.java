package com.parkshare.controller;

import com.parkshare.model.Booking;
import com.parkshare.repository.BookingRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/pay")
public class PaymentController {

    private final BookingRepository bookings;

    @Value("${stripe.api.key}") private String stripeKey;
    @Value("${app.frontend.url}") private String frontendUrl;

    public PaymentController(BookingRepository bookings){ this.bookings = bookings; }

    @PostConstruct public void init(){ if (stripeKey!=null && !stripeKey.isBlank()) Stripe.apiKey = stripeKey; }

    @PostMapping("/create-checkout-session")
    public Map<String,String> createCheckout(@RequestBody Map<String,Object> body) throws StripeException {
        String bookingId = String.valueOf(body.get("bookingId"));
        Booking b = bookings.findById(bookingId).orElseThrow();
        long amountCents = Math.round((b.getPrice()!=null? b.getPrice():0)*100);

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(frontendUrl + "/success.html?booking="+bookingId)
                .setCancelUrl(frontendUrl + "/payment.html")
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("usd")
                                .setUnitAmount(amountCents)
                                .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName("Parking: "+b.getSlotId())
                                        .build())
                                .build())
                        .build())
                .putMetadata("bookingId", bookingId)
                .build();

        Session session = Session.create(params);
        return Map.of("url", session.getUrl());
    }
}
