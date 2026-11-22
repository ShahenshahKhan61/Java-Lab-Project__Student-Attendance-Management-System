package com.example.studentattendance.controllers;

import com.example.studentattendance.services.AttendanceService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceController {

    @FXML
    private TextField nameField;
    @FXML
    private TextField searchField;
    @FXML
    private ListView<String> studentList;
    @FXML
    private Label totalLabel, presentLabel, absentLabel, lateLabel,
            studentPercentageLabel, totalPercentageLabel;
    @FXML
    private Label selectedLabel, selectedPresentLabel,
            selectedAbsentLabel, selectedLateLabel;

    private ObservableList<String> students = FXCollections.observableArrayList();
    private AttendanceService service = new AttendanceService();

    // Map serial number in ListView -> real DB id
    private Map<Integer, Integer> serialToDbId = new HashMap<>();

    @FXML
    public void initialize() {

        studentList.setItems(students);
        refreshList();

        studentList.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> updateSelectedStudentCounts(newSel)
        );

        // Live search
        searchField.textProperty().addListener((obs, oldText, newText) -> {

            String query = newText.trim().toLowerCase();
            List<String> rawList = service.loadAttendance();

            students.clear();
            serialToDbId.clear();

            int serial = 1;

            for (String record : rawList) {

                String[] parts = record.split("\\|");
                int dbId = Integer.parseInt(parts[1]);
                String nameStatus = parts[0];
                String studentName = nameStatus.split(" - ")[0];

                if (studentName.toLowerCase().contains(query)) {
                    serialToDbId.put(serial, dbId);
                    students.add(serial + " - " + nameStatus);
                    serial++;
                }}
            updateTotalCounts();
        });

        // Color rows based on status
        studentList.setCellFactory(lv -> new ListCell<>() {

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);

                    String status = item.substring(item.lastIndexOf("-") + 2).trim();

                    switch (status) {
                        case "Present" -> setStyle("-fx-background-color: lightgreen;");
                        case "Absent" -> setStyle("-fx-background-color: red;");
                        case "Late" -> setStyle("-fx-background-color: orange;");
                        case "Not Marked" -> setStyle("-fx-background-color: lightgray;");
                        default -> setStyle("");
                    }}}});}

    // ================= ADD STUDENT =================
    @FXML
    private void addStudent() {
        String name = nameField.getText();
        if (name == null || name.trim().isEmpty()) return;
        service.addStudent(name);
        nameField.clear();
        refreshList();}

    // ================= MARK ATTENDANCE =================
    @FXML
    private void markPresent() {
        markSelected("Present");
    }
    @FXML
    private void markAbsent() {
        markSelected("Absent");
    }
    @FXML
    private void markLate() {
        markSelected("Late");
    }
    @FXML
    private void markNotMarked() {
        markSelected("Not Marked");
    }

    private void markSelected(String status) {

        String selected = studentList.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        int serial = Integer.parseInt(selected.split(" - ")[0]);
        int dbId = serialToDbId.get(serial);

        switch (status) {
            case "Present" -> service.markPresent(dbId);
            case "Absent" -> service.markAbsent(dbId);
            case "Late" -> service.markLate(dbId);
            case "Not Marked" -> service.markNotMarked(dbId);
        }
        refreshList(); }

    // ================= DELETE STUDENT =================
    @FXML
    private void deleteStudent() {

        String selected = studentList.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        int serial = Integer.parseInt(selected.split(" - ")[0]);
        int dbId = serialToDbId.get(serial);

        service.deleteStudent(dbId);
        refreshList();}

    // ================= EDIT STUDENT NAME =================
    @FXML
    private void editStudentName() {

        String selected = studentList.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Edit Student Name");
        dialog.setHeaderText("Edit Name for Selected Student");
        dialog.setContentText("Enter new name:");

        dialog.showAndWait().ifPresent(newName -> {

            newName = newName.trim();
            if (newName.isEmpty()) return;

            int serial = Integer.parseInt(selected.split(" - ")[0]);
            int dbId = serialToDbId.get(serial);

            service.updateStudentName(dbId, newName);
            refreshList(); });}

    // ================= CLEAR ALL =================
    @FXML
    private void clearAll() {
        service.clearAll();
        refreshList();}

    // ================= REFRESH LIST =================
    @FXML
    private void refreshList() {

        List<String> rawList = service.loadAttendance();

        students.clear();
        serialToDbId.clear();
        int serial = 1;

        for (String record : rawList) {

            String[] parts = record.split("\\|");
            int dbId = Integer.parseInt(parts[1]);
            String nameStatus = parts[0];

            serialToDbId.put(serial, dbId);
            students.add(serial + " - " + nameStatus);
            serial++;
        }
        updateTotalCounts();}

    // ================= UPDATE TOTAL COUNTS =================
    private void updateTotalCounts() {

        totalLabel.setText("Total Students: " + students.size());
        presentLabel.setText("Present: " + service.getTotalPresent());
        absentLabel.setText("Absent: " + service.getTotalAbsent());
        lateLabel.setText("Late: " + service.getTotalLate());

        double totalPercent = service.getTotalAttendancePercentage();
        totalPercentageLabel.setText(
                String.format("Total %%: %.2f%%", totalPercent)
        );}

    // ================= UPDATE SELECTED STUDENT COUNTS =================
    private void updateSelectedStudentCounts(String selected) {

        if (selected == null) {
            selectedLabel.setText("Selected Student: 0");
            selectedPresentLabel.setText("Present: 0");
            selectedAbsentLabel.setText("Absent: 0");
            selectedLateLabel.setText("Late: 0");
            studentPercentageLabel.setText("Student %: 0");
            return;}

        String studentName = selected.split(" - ")[1];

        selectedLabel.setText("Selected Student: " + studentName);
        selectedPresentLabel.setText(
                "Present: " + service.getStudentStatusCount(studentName, "Present")
        );
        selectedAbsentLabel.setText(
                "Absent: " + service.getStudentStatusCount(studentName, "Absent")
        );
        selectedLateLabel.setText(
                "Late: " + service.getStudentStatusCount(studentName, "Late")
        );

        double percent = service.getStudentAttendancePercentage(studentName);
        studentPercentageLabel.setText(
                String.format("Student %%: %.2f%%", percent)
        );}

    // ================= EXPORT CSV =================
    @FXML
    private void exportCSV() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Save CSV File");
        fileChooser.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        java.io.File file = fileChooser.showSaveDialog(studentList.getScene().getWindow());

        if (file != null) {
            service.exportCSV(file.getAbsolutePath());
        }}

    // ================= LOGOUT =================
    @FXML
    private void logout() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/studentattendance/login.fxml")
            );

            Stage stage = (Stage) studentList.getScene().getWindow();
            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
            stage.setTitle("Login");

        } catch (Exception e) {
            e.printStackTrace();
        }}
}
