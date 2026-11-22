package com.example.studentattendance.controllers;

import com.example.studentattendance.utils.SingletonConnection;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;


public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    @FXML
    private void login() {
        String user = usernameField.getText();
        String pass = passwordField.getText();


        try (Connection con = SingletonConnection.getConnection();
             Statement st = con.createStatement()) {

            ResultSet rs = st.executeQuery(
                    "SELECT * FROM users WHERE username='" + user + "' AND password='" + pass + "'"
            );

            if (rs.next()) {

                Stage stage = (Stage) usernameField.getScene().getWindow();
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/com/example/studentattendance/attendance.fxml")
                );
                stage.setScene(new Scene(loader.load()));
                stage.setTitle("Student Attendance System");
            } else {
                messageLabel.setText("Invalid username or password");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}