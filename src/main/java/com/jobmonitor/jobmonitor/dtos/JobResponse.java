package com.jobmonitor.jobmonitor.dtos;

import java.time.Instant;

public class JobResponse {
    private Integer jobId;
    private String sourceFile;
    private String status;
    private int totalEntries;
    private int validEntries;
    private int rejectedEntries;
    private Instant timeStarted;
    private Instant timeCompleted;

    public void setJobId(Integer jobId){
        this.jobId = jobId;
    }

    public void setSourceFile(String sourceFile){
        this.sourceFile = sourceFile;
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
    public void setRejectedEntries(Integer rejectedEntries){
        this.rejectedEntries = rejectedEntries;
    }

    public void setTimeStarted(Instant timeStarted){
        this.timeStarted = timeStarted;
    }

    public void setTimeCompleted(Instant timeCompleted){
        this.timeCompleted = timeCompleted;
    }


    public Integer getJobId(){
        return jobId;
    }





}
