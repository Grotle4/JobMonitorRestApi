package com.jobmonitor.jobmonitor;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.sql.Connection;
import java.sql.SQLException;

@SpringBootApplication
public class ApiHandler {

    public static void main(String[] args) throws SQLException {
        SpringApplication.run(ApiHandler.class, args);
        DbHandler db = new DbHandler();
        Connection conn = db.loadDbConnection();
    }


}
