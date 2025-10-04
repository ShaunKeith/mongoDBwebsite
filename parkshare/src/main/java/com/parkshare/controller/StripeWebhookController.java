package com.parkshare.controller;

import com.parkshare.model.Booking;
import com.parkshare.repository.BookingRepository;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stripe")
public class StripeWebhookController {

    private final BookingRepository bookings;

    @Value("${stripe.webhook.secret}") private String webhookSecret;

    public StripeWebhookController(BookingRepository bookings){ this.bookings = bookings; }

    @PostMapping("/webhook")
    public String handle(@RequestHeader("Stripe-Signature") String sig, @RequestBody String payload) throws SignatureVerificationException {
        Event event = Webhook.constructEvent(payload, sig, webhookSecret);
        if ("checkout.session.completed".equals(event.getType())){
            var obj = (Session) event.getDataObjectDeserializer().getObject().orElse(null);
            if (obj!=null && obj.getMetadata()!=null && obj.getMetadata().get("bookingId")!=null){
                String id = obj.getMetadata().get("bookingId");
                bookings.findById(id).ifPresent(b -> {
                    b.setStatus(Booking.Status.PAID);
                    bookings.save(b);
                });
            }
        }
        return "ok";
    }
}
