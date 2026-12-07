package com.jobmonitor.jobmonitor.records;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Date;

@Entity
@Table(name = "entries")
public class EntryRecord {
    @Id
    private int entryId;
    private int jobId;

    private Date processedAt;
    private String sourceFile;
    private int customerId;
    private int validity;
    private String rejectedReason;

//    public void setStatus(String status) {
//        this.status = status;
//    }
//
//    public void setTotalRecords(int total) {
//        this.totalEntries = total;
//    }
//
//    public void setValidRecords(int valid) {
//        this.validEntries = valid;
//    }
//
//    public void setRejectedRecords(int rejected) {
//        this.invalidEntries = rejected;
//    }

    public String getId() {
        return String.valueOf(jobId);
    }
}
