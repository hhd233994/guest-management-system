package com.example.demo.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.example.demo.dto.ImportError;
import java.util.ArrayList;
import org.springframework.stereotype.Service;
import com.example.demo.dto.ImportReport;
import com.example.demo.entity.Guest;
import com.example.demo.mapper.GuestMapper;
import com.example.demo.entity.Event;
import com.example.demo.mapper.EventMapper;
import java.util.HashSet;
import java.util.Set;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GuestService {
    private final EventMapper eventMapper;
    private final GuestMapper guestMapper;

    public GuestService(EventMapper eventMapper, GuestMapper guestMapper){
    this.guestMapper = guestMapper;
    this.eventMapper = eventMapper;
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
    @Transactional
    public ImportReport importGuests(int eventId, InputStream inputStream) throws IOException{
        Event event = eventMapper.findById((eventId));
          if(event == null){
          return null;
    }
        Set<String> existingPhones = new HashSet<>();
          for(Guest g : guestMapper.findByEventId(eventId)){
            existingPhones.add(g.getPhone());
          }
          
          List<Guest> validGuests = new ArrayList<>();
          Set<String> seenPhones = new HashSet<>();
          
        int totalCount = 0;
        int validCount = 0;
        int errorCount = 0;

        List<ImportError> errors = new ArrayList<>();

        DataFormatter formatter = new DataFormatter();
        
        try(Workbook workbook = new XSSFWorkbook(inputStream)){
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i<=sheet.getLastRowNum();i++){
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }
                String name = formatter.formatCellValue(row.getCell(0)).trim();
                String phone = formatter.formatCellValue(row.getCell(1)).trim();
                String company = formatter.formatCellValue(row.getCell(2)).trim();
                String title = formatter.formatCellValue(row.getCell(3)).trim();
                if(name.isEmpty() && phone.isEmpty() && company.isEmpty() && title.isEmpty()){
                    continue;
                }
                totalCount++;
                List<String> rowErrors = new ArrayList<>();
                if(name.isEmpty()){
                    rowErrors.add("嘉宾姓名不能为空");
                }
                if(phone.isEmpty()){
                    rowErrors.add("手机号不能为空");
                }else if(!phone.matches("^1\\d{10}$")){
                    rowErrors.add("手机号格式不正确");
                }else if(seenPhones.contains(phone)){
                    rowErrors.add("表内手机号重复");
                }else if(existingPhones.contains(phone)){
                    rowErrors.add("该手机号已报名该活动");
                }
                if(rowErrors.isEmpty() && existingPhones.size() + validGuests.size() >= event.getMaxGuests()){
                        rowErrors.add("超出活动人数上限");
                    }
                if(!rowErrors.isEmpty()){
                    errorCount++;
                    errors.add( new ImportError(i+1,String.join(";", rowErrors)));
                }
                else{
                    validCount++;
                    seenPhones.add(phone);
                    Guest guest = new Guest();
                    guest.setEventId(eventId);

                    guest.setName(name);

                    guest.setPhone(phone);

                    guest.setCompany(company);

                    guest.setTitle(title);
                    validGuests.add(guest);
                }
               
            }
        }
        for(Guest guest : validGuests){
            guestMapper.insert(guest);
        }
        return new ImportReport(totalCount, validCount, errorCount, errors);
    }
    
}
