package com.jobmonitor.jobmonitor;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbHandler {
    static Dotenv dotenv = Dotenv.configure()
                        .ignoreIfMissing()
                        .load();

    static String dbUser = dotenv.get("DB_USER");
    static String dbURL = dotenv.get("DB_URL");
    static String dbPass = dotenv.get("DB_PASS");

    public Connection loadDbConnection() throws SQLException {
        try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPass)) {
            System.out.println("Connected to MySQL successfully!");
            return conn;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        throw new SQLException();
    }

}
