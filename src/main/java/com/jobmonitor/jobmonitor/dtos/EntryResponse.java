package com.jobmonitor.jobmonitor.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;
import java.time.LocalTime;

@JsonPropertyOrder({
        "entryId",
        "customerId",
        "jobId",
        "processedAt",
        "sourceFile",
        "validity",
        "rejectedReasons"
})
public class EntryResponse {

    private int entryId;
    private int customerId;
    private int jobId;
    private LocalDateTime processedAt;
    private String sourceFile;
    private boolean validity;
    private String rejectedReason;

    public void setEntryId(int entryId){
        this.entryId = entryId;
    }

    public void setJobId(int jobId){
        this.jobId = jobId;
    }

    public void setCustomerId(int customerId){
        this.customerId = customerId;
    }

    public void setProcessedAt(LocalDateTime processedAt){
        this.processedAt = processedAt;
    }

    public void setSourceFile(String sourceFile){
        this.sourceFile = sourceFile;
    }

    public void setValidity(boolean validity){
        this.validity = validity;
    }

    public void setRejectedReason(String rejectedReason){
        this.rejectedReason = rejectedReason;
    }

    public int getEntryId(){
        return entryId;
    }

    public int getCustomerId(){
        return customerId;
    }

    public int getJobId(){
        return jobId;
    }

    public LocalDateTime getProcessedAt(){
        return processedAt;
    }

    public String getSourceFile(){
        return sourceFile;
    }

    public boolean getValidity(){
        return validity;
    }

    public String getRejectedReason(){
        return rejectedReason;
    }
}
