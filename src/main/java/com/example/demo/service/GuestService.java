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
    public ImportReport previewImport(int eventId, InputStream inputStream) throws IOException{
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
                }
                if(!rowErrors.isEmpty()){
                    errorCount++;
                    errors.add( new ImportError(i+1,String.join(";", rowErrors)));
                }else{
                    validCount++;
                }
               
            }
        }
        return new ImportReport(totalCount, validCount, errorCount, errors);
    }
}
