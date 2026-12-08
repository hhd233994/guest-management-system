package com.example.demo.dto;
    
public class ImportError {
    private int rowNum;
    private String reason;

    public ImportError(int rowNum, String reason){
        this.rowNum = rowNum;
        this.reason = reason;
    }

    public int getRowNum(){
        return rowNum;
    }

    public String getReason(){
        return reason;
    }
}
