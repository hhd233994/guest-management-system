package com.example.demo.dto;
import java.util.List;

public class ImportReport {
    private int totalCount;
    private int validCount;
    private int errorCount;
    private List<ImportError> errors;

    public ImportReport(int totalCount,int validCount,int errorCount,List<ImportError> errors){
        this.totalCount =totalCount;
        this.validCount =validCount;
        this.errorCount =errorCount;
        this.errors = errors;
    }
    public int getTotalCount(){
        return totalCount;
    }
    public int getValidCount(){
        return validCount;
    }
    public int getErrorCount(){
        return errorCount;
    }
    public List<ImportError> getErrors(){
        return errors;
    }
}
