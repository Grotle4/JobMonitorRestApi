package com.jobmonitor.jobmonitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.sql.SQLException;

@SpringBootApplication
public class ApiHandler {

    public static void main(String[] args) throws SQLException {
        SpringApplication.run(ApiHandler.class, args);
    }
}
