package com.jobmonitor.jobmonitor.dtos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.jobmonitor.jobmonitor.records.JobRecord;
import engine.BatchProcessingEngine;
import org.springframework.cglib.core.Local;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import engine.Row;


@JsonPropertyOrder({
        "jobId",
        "status",
        "timeStarted",
        "timeCompleted",
        "totalEntries",
        "validEntries",
        "invalidEntries",
        "rejectedEntries",
})
public class JobResponse {
    JobRecord job;
    private Integer jobId;
    private String status;
    private int totalEntries;
    private int validEntries;
    private int invalidEntries;
    private int rejectedEntries;
    private LocalDateTime timeStarted;
    private LocalDateTime timeCompleted;
    private List<Row> allFiles = new ArrayList<>();

    public void setJob(JobRecord job){
        this.job = job;
    }

    public void setJobId(Integer jobId){
        this.jobId = jobId;
    }

    public void setStatus(String status){
        this.status = status;
    }

    public void setTotalEntries(Integer totalEntries){
        this.totalEntries = totalEntries;
    }

    public void setValidEntries(Integer validEntries){
        this.validEntries = validEntries;
    }

    public void setInvalidEntries(Integer invalidEntries){
        this.invalidEntries = invalidEntries;
    }

    public void setRejectedEntries(Integer rejectedEntries){
        this.rejectedEntries = rejectedEntries;
    }

    public void setTimeStarted(LocalDateTime timeStarted){
        this.timeStarted = timeStarted;
    }

    public void setTimeCompleted(LocalDateTime timeCompleted){
        this.timeCompleted = timeCompleted;
    }

    public void setAllFiles(List<Row> passed, List<Row> failed){
        this.allFiles.addAll(passed);
        this.allFiles.addAll(failed);
    }

    @JsonIgnore
    public JobRecord getJob(){
        return job;
    }

    public Integer getJobId(){
        return jobId;
    }

    public String getStatus(){
        return status;
    }

    public Integer getTotalEntries(){
        return totalEntries;
    }

    public Integer getValidEntries(){
        return validEntries;
    }

    public Integer getInvalidEntries(){
        return invalidEntries;
    }

    public Integer getRejectedEntries(){
        return rejectedEntries;
    }

    public LocalDateTime getTimeStarted(){
        return timeStarted;
    }

    public LocalDateTime getTimeCompleted(){
        return timeCompleted;
    }

    @JsonIgnore
    public List<Row> getAllFiles(){
        return allFiles;
    }




}
