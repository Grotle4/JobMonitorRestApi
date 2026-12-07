package com.jobmonitor.jobmonitor.records;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Date;

@Entity
@Table(name = "jobs")
public class JobRecord {

    @Id
    private int jobId;

    private Date timeRan = new Date();
    private Date timeCompleted = new Date();
    private String status;
    private int totalEntries;
    private int validEntries;
    private int invalidEntries;
    private int rejectedEntries;
    private int filesProcessed;

    public void setStatus(String status) {
        this.status = status;
    }

    public void setTotalRecords(int total) {
        this.totalEntries = total;
    }

    public void setValidRecords(int valid) {
        this.validEntries = valid;
    }

    public void setRejectedRecords(int rejected) {
        this.invalidEntries = rejected;
    }

    public void setId(int id) {
        this.jobId = id;
    }

    public String getId() {
        return String.valueOf(jobId);
    }
}
