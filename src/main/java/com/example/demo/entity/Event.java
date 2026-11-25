package com.example.demo.entity;
import java.time.LocalDate;

public class Event {
    private Integer id;
    private String name;
    private LocalDate eventDate;
    private String location;
    private Integer maxGuests;
    private String description;
    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public LocalDate getEventDate() {
        return eventDate;
    }
    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }
    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }
    public Integer getMaxGuests() {
        return maxGuests;
    }
    public void setMaxGuests(Integer maxGuests) {
        this.maxGuests = maxGuests;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

}
