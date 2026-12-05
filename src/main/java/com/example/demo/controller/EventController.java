package com.example.demo.controller;

import java.util.List;
import com.example.demo.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.EventService;
import com.example.demo.entity.Event;

@RestController
public class EventController {
    private final EventService eventService;

    public EventController(EventService eventService){
        this.eventService=eventService;
    }

    @PostMapping("/events")
    public Result<Event> createEvent(@RequestBody Event event) {
        return Result.ok(eventService.create(event));
    }

    @GetMapping("/events")
    public Result<List<Event>> getEvents(){
        return Result.ok(eventService.findAll());
    }
}
