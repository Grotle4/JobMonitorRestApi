package com.jobmonitor.jobmonitor.records;

import jakarta.persistence.*;
import org.springframework.cglib.core.Local;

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

    private LocalTime timeRan;
    private LocalTime timeCompleted;
    private String status;
    private int totalEntries;
    private int validEntries;
    private int invalidEntries;
    private int rejectedEntries;
    private int filesProcessed;

    @OneToMany(mappedBy = "job")
    private List<EntryRecord> entries = new ArrayList<>();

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

    public void setTimeRan(LocalTime timeRan) {
        this.timeRan = timeRan;
    }

    public String getId() {
        return String.valueOf(jobId);
    }


}
