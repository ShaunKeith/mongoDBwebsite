package com.parkshare.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "slots")
public class ParkingSlot {
    @Id
    private String id;
    private String location;
    private String size;
    private boolean available;
    private Double price;

    public ParkingSlot() {}
    public ParkingSlot(String id, String location, String size, boolean available, Double price) {
        this.id = id; this.location = location; this.size = size; this.available = available; this.price = price;
    }

    // getters/setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
}