package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.entity.Guest;
import com.example.demo.mapper.GuestMapper;

@Service
public class GuestService {
    private final GuestMapper guestMapper;

    public GuestService(GuestMapper guestMapper){
    this.guestMapper = guestMapper;
    }

    public Guest create(Guest guest){
        guestMapper.insert(guest);
        return guest;
    }

    public List<Guest> findPage(int page, int size){
        int offset = (page - 1) * size;
        return guestMapper.findPage(size, offset);
    }

    public List<Guest> search(String keyword){
        return guestMapper.search(keyword);
    }

    public boolean update(int id, Guest guest){
        guest.setId(id);
        int rows = guestMapper.update(guest);

        if(rows > 0){
            return true;
        }
        return false;
    }

    public boolean delete(int id){
        int rows = guestMapper.deleteById(id);
        if (rows > 0) {
            return true;
        }
        return false;
    }

    public List<Guest> findByEventId(int eventId){
        return guestMapper.findByEventId(eventId);
    }

    public Guest findById(int id){
        return guestMapper.findById(id);
    }
}
