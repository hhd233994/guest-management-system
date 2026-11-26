package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.Event;
import com.example.demo.mapper.EventMapper;



@Service
public class EventService {

   private final EventMapper eventMapper;

   public EventService(EventMapper eventMapper) {
        this.eventMapper = eventMapper;
    }

    public Event create(Event event){
        eventMapper.insert(event);
        return event;
    }
    public List<Event> findAll(){
        return eventMapper.findAll();
    }
}
