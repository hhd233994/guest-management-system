package com.example.demo.controller;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;
import com.example.demo.dto.ImportReport;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.example.demo.common.Result;
import com.example.demo.entity.Guest;
import com.example.demo.service.GuestService;
import java.util.List;
import jakarta.validation.Valid;

@RestController
public class GuestController {
    private final GuestService guestService;

    public GuestController(GuestService guestService){
    this.guestService = guestService;
    }

    @PostMapping("/guests")
    public Result<Guest> createGuest(@Valid @RequestBody Guest guest){
       return  Result.ok(guestService.create(guest));
    }

    @GetMapping("/guests")
    public Result<List<Guest>> getGuests(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size){
        return Result.ok(guestService.findPage(page, size));
    }

    @GetMapping("/guests/search")
    public Result<List<Guest>> searchGuests(@RequestParam String keyword){
        return Result.ok(guestService.search(keyword));
    }

    @PutMapping("/guests/{id}")
    public Result<String> updateGuest(@PathVariable int id, @Valid @RequestBody Guest guest){
        boolean ok = guestService.update(id, guest);

        if (ok) {
            return Result.ok("更新成功");
        }
        return Result.error(404,"没有找到嘉宾");
    }

    @DeleteMapping("/guests/{id}")
    public Result<String> deleteGuest(@PathVariable int id){
        boolean ok = guestService.delete(id);
        
        if (ok) {
            return Result.ok("删除成功");
        }
        return Result.error(404,"没有找到嘉宾");
    }
    @GetMapping("/guests/by-event")
    public Result<List<Guest>>getGuestsByEvent(@RequestParam int eventId){
        return Result.ok(guestService.findByEventId(eventId));
    }

    @GetMapping("/guests/{id}")
    public Result<Guest> findById(@PathVariable int id){
        Guest guest = guestService.findById(id);
     if (guest == null) {
        return Result.error(404, "没有找到嘉宾");
 }
         return Result.ok(guest);
    }

    @PostMapping("/guests/import")
    public Result<ImportReport> importGuests (@RequestParam int eventId,@RequestParam ("file") MultipartFile file)throws IOException{
        if(file.isEmpty()){
            return Result.error(400, "上传文件不能为空");
        }
        ImportReport report = guestService.importGuests(eventId, file.getInputStream());
        if(report == null){
            return Result.error(404, "没有找到活动");
        }
        return Result.ok(report);
    }
}
