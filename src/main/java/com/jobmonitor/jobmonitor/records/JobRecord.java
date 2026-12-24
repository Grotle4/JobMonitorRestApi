package com.jobmonitor.jobmonitor.records;

import jakarta.persistence.*;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "jobs")
public class JobRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int jobId;

    private LocalDateTime timeRan;
    private LocalDateTime timeCompleted;
    private String status;
    private int totalEntries;
    private int validEntries;
    private int invalidEntries;
    private int rejectedEntries;
    private int filesProcessed;

    @OneToMany(mappedBy = "job")
    private List<EntryRecord> entries = new ArrayList<>();

    public void setStatus(String stat) {
        this.status = stat;
    }

    public void setTotalRecords(int total) {
        this.totalEntries = total;
    }

    public void setValidRecords(int valid) {
        this.validEntries = valid;
    }

    public void setInvalidRecords(int failed) {
        this.invalidEntries = failed;
    }

    public void setRejectedEntries(int rejected) {
        this.rejectedEntries = rejected;
    }

    public void setFilesProcessed(int files) {
        this.filesProcessed = files;
    }

    public void setTimeRan(LocalDateTime timeRan) {
        this.timeRan = timeRan;
    }

    public void setTimeCompleted(LocalDateTime timeCompleted) {
        this.timeCompleted = timeCompleted;
    }


    public int getId() {
        return jobId;
    }

    public String getStatus() {
        return status;
    }
    public LocalDateTime getTimeRan() {
        return timeRan;
    }
    public LocalDateTime getTimeCompleted() {
        return timeCompleted;
    }
    public int getTotalEntries() {
        return totalEntries;
    }
    public int getValidEntries() {
        return validEntries;
    }
    public int getInvalidEntries() {
        return invalidEntries;
    }
    public int getRejectedEntries() {
        return rejectedEntries;
    }


}
