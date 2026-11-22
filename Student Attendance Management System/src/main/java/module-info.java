module com.example.studentattendance {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.studentattendance.controllers to javafx.fxml;
    opens com.example.studentattendance.models to javafx.fxml;
    opens com.example.studentattendance.utils to javafx.fxml;
    opens com.example.studentattendance.services to javafx.fxml;

    opens com.example.studentattendance to javafx.graphics, javafx.fxml;

    exports com.example.studentattendance.controllers;
    exports com.example.studentattendance.models;
    exports com.example.studentattendance.utils;
    exports com.example.studentattendance.services;
    exports com.example.studentattendance;
}
