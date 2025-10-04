package com.parkshare.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "bookings")
public class Booking {
    @Id
    private String id;

    private String slotId;     // references ParkingSlot._id
    private String userEmail;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Double price;
    private Status status = Status.BOOKED;

    public enum Status { BOOKED, PAID, CANCELLED }

    public Booking() {}
    public Booking(String id, String slotId, String userEmail, LocalDateTime startTime, LocalDateTime endTime, Double price, Status status) {
        this.id = id;
        this.slotId = slotId;
        this.userEmail = userEmail;
        this.startTime = startTime;
        this.endTime = endTime;
        this.price = price;
        this.status = status;
    }

    // getters/setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSlotId() { return slotId; }
    public void setSlotId(String slotId) { this.slotId = slotId; }
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}