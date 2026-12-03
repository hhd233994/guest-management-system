package com.example.demo.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.Guest;
import com.example.demo.service.GuestService;
import java.util.List;

@RestController
public class GuestController {
    private final GuestService guestService;

    public GuestController(GuestService guestService){
    this.guestService = guestService;
    }

    @PostMapping("/guests")
    public Guest createGuest(@RequestBody Guest guest){
       return  guestService.create(guest);
    }

    @GetMapping("/guests")
    public List<Guest> getGuests(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size){
        return guestService.findPage(page, size);
    }

    @GetMapping("/guests/search")
    public List<Guest> searchGuests(@RequestParam String keyword){
        return guestService.search(keyword);
    }

    @PutMapping("/guests/{id}")
    public String updateGuest(@PathVariable int id, @RequestBody Guest guest){
        boolean ok = guestService.update(id, guest);

        if (ok) {
            return "更新成功";
        }
        return "没有找到嘉宾";
    }

    @DeleteMapping("/guests/{id}")
    public String deleteGuest(@PathVariable int id){
        boolean ok = guestService.delete(id);
        
        if (ok) {
            return "删除成功";
        }
        return "没有找到嘉宾";
    }
    @GetMapping("/guests/by-event")
    public List<Guest> getGuestsByEvent(@RequestParam int eventId){
        return guestService.findByEventId(eventId);
    }

    @GetMapping("/guests/{id}")
    public Guest findById(@PathVariable int id){
        return guestService.findById(id);
    }
}
