package com.example.studentattendance.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SingletonConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/student_attendance";
    private static final String USER = "root";
    private static final String PASSWORD = "Shahenshah61";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}