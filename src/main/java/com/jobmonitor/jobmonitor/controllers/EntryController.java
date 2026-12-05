package com.jobmonitor.jobmonitor.controllers;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@RestController
@RequestMapping("/api/entries")
public class EntryController {

    @RequestMapping("/**")
    public String catchAll(){
        return "not a valid endpoint";
    }

    @GetMapping("/{id}")
    public String getSpecificEntry(@PathVariable int id) {
        return "finding entry with id: " + id;
    }

    @GetMapping("/valid")
    public String getValidEntries(){
        return "getting entries";
    }

    @GetMapping("/invalid")
    public String getInvalidEntries(){
        return "getting invalid entries";
    }


    @GetMapping("/customer/{customedId}")
        public String getSpecificJob(@PathVariable int customerId){
            return "getting entries with customer id: " + customerId;
        }

    @GetMapping("/jobs/{jobId}")
    public String getJobStats(@PathVariable int jobId){
        return "getting job stats for job: " + jobId;
    }
}
