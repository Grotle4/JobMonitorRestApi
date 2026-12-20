package com.jobmonitor.jobmonitor.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.jobmonitor.jobmonitor.records.JobRecord;
import org.springframework.cglib.core.Local;

import java.time.Instant;
import java.time.LocalTime;
import java.util.Locale;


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
    private LocalTime timeStarted;
    private LocalTime timeCompleted;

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

    public void setTimeStarted(LocalTime timeStarted){
        this.timeStarted = timeStarted;
    }

    public void setTimeCompleted(LocalTime timeCompleted){
        this.timeCompleted = timeCompleted;
    }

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

    public LocalTime getTimeStarted(){
        return timeStarted;
    }

    public LocalTime getTimeCompleted(){
        return timeCompleted;
    }





}
