/*package com.parkshare.controller;

import com.parkshare.model.ParkingSlot;
import com.parkshare.repository.ParkingSlotRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/slots")
public class ParkingSlotController {
    private final ParkingSlotRepository repository;
    public ParkingSlotController(ParkingSlotRepository repository){ this.repository = repository; }

    @PostMapping
    public ParkingSlot create(@RequestBody ParkingSlot slot){
        if (slot.getPrice() == null) slot.setPrice(0.0);
        if (slot.getSize() == null) slot.setSize("Medium");
        if (slot.getLocation() == null) slot.setLocation("Unknown");
        if (slot.isAvailable() != true) slot.setAvailable(true);
        return repository.save(slot);
    }

    @GetMapping
    public List<ParkingSlot> all(){ return repository.findAll(); }

    @GetMapping("/{id}")
    public ParkingSlot one(@PathVariable String id){ return repository.findById(id).orElseThrow(); }

    @PutMapping("/{id}")
    public ParkingSlot update(@PathVariable String id, @RequestBody ParkingSlot s){
        var slot = repository.findById(id).orElseThrow();
        if (s.getLocation()!=null) slot.setLocation(s.getLocation());
        if (s.getSize()!=null) slot.setSize(s.getSize());
        slot.setAvailable(s.isAvailable());
        if (s.getPrice()!=null) slot.setPrice(s.getPrice());
        return repository.save(slot);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id){ repository.deleteById(id); }
}
*/
package com.parkshare.controller;

import com.parkshare.model.ParkingSlot;
import com.parkshare.repository.ParkingSlotRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/slots")
public class ParkingSlotController {
    private final ParkingSlotRepository repository;
    public ParkingSlotController(ParkingSlotRepository repository){ this.repository = repository; }

    @PostMapping
    public ParkingSlot create(@RequestBody ParkingSlot slot){
        if (slot.getPrice() == null) slot.setPrice(0.0);
        if (slot.getSize() == null) slot.setSize("Medium");
        if (slot.getLocation() == null) slot.setLocation("Unknown");
        if (!slot.isAvailable()) slot.setAvailable(true);
        return repository.save(slot);
    }

    // ➜ supports ?onlyAvailable=true to hide booked slots
    @GetMapping
    public List<ParkingSlot> all(@RequestParam(name = "onlyAvailable", required = false) Boolean onlyAvailable){
        if (Boolean.TRUE.equals(onlyAvailable)) return repository.findByAvailableTrue();
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ParkingSlot one(@PathVariable String id){ return repository.findById(id).orElseThrow(); }

    @PutMapping("/{id}")
    public ParkingSlot update(@PathVariable String id, @RequestBody ParkingSlot s){
        var slot = repository.findById(id).orElseThrow();
        if (s.getLocation()!=null) slot.setLocation(s.getLocation());
        if (s.getSize()!=null) slot.setSize(s.getSize());
        slot.setAvailable(s.isAvailable());
        if (s.getPrice()!=null) slot.setPrice(s.getPrice());
        return repository.save(slot);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id){ repository.deleteById(id); }
}
