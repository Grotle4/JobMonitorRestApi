package com.jobmonitor.jobmonitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class JobAPI {

    public static void main(String[] args) {
        SpringApplication.run(JobAPI.class, args);
    }
@PostMapping("/test")
    public String test(){
        return "this is a test";
}

@GetMapping("/test")
    public String getTest(){
        return "this is our get test";
}

}
