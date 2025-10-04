package com.parkshare.controller;

import com.parkshare.model.Booking;
import com.parkshare.repository.BookingRepository;
import com.parkshare.repository.ParkingSlotRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingRepository bookings;
    private final ParkingSlotRepository slots;

    public BookingController(BookingRepository bookings, ParkingSlotRepository slots){
        this.bookings = bookings; this.slots = slots;
    }

    // Create booking (marks slot unavailable)
    @PostMapping
    public Booking create(@RequestBody Map<String,Object> req){
        String slotId = String.valueOf(req.get("slotId"));
        var slot = slots.findById(slotId).orElseThrow();

        var b = new Booking();
        b.setSlotId(slot.getId());
        b.setUserEmail(String.valueOf(req.getOrDefault("userEmail","guest@example.com")));
        b.setStartTime(req.get("startTime")!=null ? LocalDateTime.parse(req.get("startTime").toString().replace("Z","")) : LocalDateTime.now());
        b.setEndTime(req.get("endTime")!=null ? LocalDateTime.parse(req.get("endTime").toString().replace("Z","")) : b.getStartTime().plusHours(1));
        b.setPrice(req.get("price")!=null ? Double.valueOf(req.get("price").toString()) : (slot.getPrice()!=null?slot.getPrice():0.0));
        b.setStatus(Booking.Status.BOOKED);

        // mark slot unavailable
        slot.setAvailable(false); slots.save(slot);

        return bookings.save(b);
    }




    @GetMapping public List<Booking> all(){ return bookings.findAll(); }


    @GetMapping("/by-user")
    public List<Booking> byUser(@RequestParam String email){ return bookings.findByUserEmail(email); }

    @GetMapping("/{id}")
    public Booking one(@PathVariable String id){ return bookings.findById(id).orElseThrow(); }

    @PutMapping("/{id}")
    public Booking update(@PathVariable String id, @RequestBody Booking body){
        var e = bookings.findById(id).orElseThrow();

        if (body.getSlotId()!=null && !body.getSlotId().isBlank()){
            // If slot changed, free old, occupy new
            if (!body.getSlotId().equals(e.getSlotId())){
                slots.findById(e.getSlotId()).ifPresent(old -> { old.setAvailable(true); slots.save(old); });
                var ns = slots.findById(body.getSlotId()).orElseThrow();
                ns.setAvailable(false); slots.save(ns);
                e.setSlotId(ns.getId());
            }
        }
        if (body.getUserEmail()!=null) e.setUserEmail(body.getUserEmail());
        if (body.getStartTime()!=null) e.setStartTime(body.getStartTime());
        if (body.getEndTime()!=null) e.setEndTime(body.getEndTime());
        if (body.getPrice()!=null) e.setPrice(body.getPrice());
        if (body.getStatus()!=null) e.setStatus(body.getStatus());
        return bookings.save(e);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id){
        // free the slot when a booking is removed or cancelled
        bookings.findById(id).ifPresent(b -> {
            slots.findById(b.getSlotId()).ifPresent(s -> { s.setAvailable(true); slots.save(s); });
            bookings.deleteById(id);
        });
    }
}
