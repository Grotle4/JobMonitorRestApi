package com.jobmonitor.jobmonitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@RestController
@RequestMapping("/api/jobs")
public class JobAPI {

    public static void main(String[] args) {
        SpringApplication.run(JobAPI.class, args);
    }

@RequestMapping("/**")
    public String catchAll(){
        return "not a valid endpoint";
}

@PostMapping
    public String sendJob() {
        return "creating job";
    }

@GetMapping
    public String getJobs(){
            return "getting jobs";
    }

@GetMapping("/{id}")
    public String getSpecificJob(@PathVariable int id){
        return "getting jobs with id: " + id;
}

@GetMapping("/{id}/stats")
    public String getJobStats(@PathVariable int id){
        return "getting job stats for job: " + id;
}


}
