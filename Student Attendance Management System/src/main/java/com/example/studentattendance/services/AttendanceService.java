package com.example.studentattendance.services;

import com.example.studentattendance.utils.SingletonConnection;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AttendanceService {

    // ================= ADD STUDENT =================
    public void addStudent(String name) {
        if (name == null || name.trim().isEmpty()) return;
        name = name.trim().replace("'", "''"); // escape quotes

        try (Connection con = SingletonConnection.getConnection();
             Statement stmt = con.createStatement()) {

            // Insert with today's date
            String sql = "INSERT INTO attendance(name, status, attendance_date) " +
                    "VALUES ('" + name + "', 'Not Marked', CURDATE())";
            stmt.executeUpdate(sql);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= UPDATE STUDENT NAME =================
    public void updateStudentName(int id, String newName) {
        try (Connection con = SingletonConnection.getConnection();
             Statement stmt = con.createStatement()) {
            stmt.executeUpdate("UPDATE attendance SET name='" + newName + "' WHERE id=" + id);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= DELETE STUDENT =================
    public void deleteStudent(int id) {
        try (Connection con = SingletonConnection.getConnection();
             Statement stmt = con.createStatement()) {
            stmt.executeUpdate("DELETE FROM attendance WHERE id=" + id);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= MARK STATUS =================
    public void markPresent(int id) { markStatus(id, "Present"); }
    public void markAbsent(int id)  { markStatus(id, "Absent"); }
    public void markLate(int id)    { markStatus(id, "Late"); }
    public void markNotMarked(int id) { markStatus(id, "Not Marked"); }

    private void markStatus(int id, String status) {
        try (Connection con = SingletonConnection.getConnection();
             Statement stmt = con.createStatement()) {
            stmt.executeUpdate("UPDATE attendance SET status='" + status + "' WHERE id=" + id);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= CLEAR ALL =================
    public void clearAll() {
        try (Connection con = SingletonConnection.getConnection();
             Statement stmt = con.createStatement()) {
            stmt.execute("TRUNCATE TABLE attendance");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= LOAD ATTENDANCE =================
    // Format: "name - status|dbId"
    public List<String> loadAttendance() {
        List<String> list = new ArrayList<>();
        try (Connection con = SingletonConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM attendance ORDER BY id")) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String status = rs.getString("status");
                list.add(name + " - " + status + "|" + id);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ================= TOTAL COUNTS =================
    public int getTotalPresent() { return getStatusCount("Present"); }
    public int getTotalAbsent()  { return getStatusCount("Absent"); }
    public int getTotalLate()    { return getStatusCount("Late"); }
    public int getTotalNotMarked() { return getStatusCount("Not Marked"); }

    private int getStatusCount(String status) {
        int count = 0;
        try (Connection con = SingletonConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS count FROM attendance WHERE status='" + status + "'")) {

            if (rs.next()) count = rs.getInt("count");

        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }

    // ================= STUDENT COUNTS =================
    public int getStudentStatusCount(String studentName, String status) {
        int count = 0;
        try (Connection con = SingletonConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT COUNT(*) AS count FROM attendance WHERE name='" + studentName + "' AND status='" + status + "'")) {

            if (rs.next()) count = rs.getInt("count");

        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }

    // ================= STUDENT ATTENDANCE % =================
    public double getStudentAttendancePercentage(String studentName) {
        double percent = 0;
        try (Connection con = SingletonConnection.getConnection();
             Statement stmt = con.createStatement()) {

            ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*) AS present FROM attendance WHERE name='" + studentName + "' AND status='Present'");
            int present = 0;
            if (rs.next()) present = rs.getInt("present");

            rs = stmt.executeQuery(
                    "SELECT COUNT(*) AS total FROM attendance WHERE name='" + studentName + "'");
            int total = 0;
            if (rs.next()) total = rs.getInt("total");

            if (total > 0) percent = ((double) present / total) * 100;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return percent;
    }

    // ================= TOTAL ATTENDANCE % =================
    public double getTotalAttendancePercentage() {
        double percent = 0;
        try (Connection con = SingletonConnection.getConnection();
             Statement stmt = con.createStatement()) {

            ResultSet rs = stmt.executeQuery(
                    "SELECT COUNT(*) AS present FROM attendance WHERE status='Present'");
            int totalPresent = 0;
            if (rs.next()) totalPresent = rs.getInt("present");

            rs = stmt.executeQuery("SELECT COUNT(*) AS total FROM attendance");
            int total = 0;
            if (rs.next()) total = rs.getInt("total");

            if (total > 0) percent = ((double) totalPresent / total) * 100;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return percent;
    }

    // ================= EXPORT CSV =================

    public void exportCSV(String filePath) {
        try (Connection con = SingletonConnection.getConnection();
             Statement stmt = con.createStatement();
             PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {

            pw.println("Name,Status,Attendance Date");
            ResultSet rs = stmt.executeQuery("SELECT name, status, attendance_date FROM attendance");

            while (rs.next()) {
                String name = rs.getString("name");
                String status = rs.getString("status");
                String date = rs.getString("attendance_date");
                pw.println(name + "," + status + "," + date);
            }

            System.out.println("Exported CSV successfully to " + filePath);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
