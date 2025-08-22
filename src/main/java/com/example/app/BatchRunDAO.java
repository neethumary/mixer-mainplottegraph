package com.example.app;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BatchRunDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/mixer?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "Computer@1"; // <-- change if needed

    public List<BatchRun> getAll() {
        List<BatchRun> list = new ArrayList<>();
        String q = "SELECT * FROM batch_run ORDER BY id";
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(q)) {
            while (rs.next()) {
                list.add(new BatchRun(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("monday"),
                        rs.getInt("tuesday"),
                        rs.getInt("wednesday"),
                        rs.getInt("thursday"),
                        rs.getInt("friday"),
                        rs.getInt("saturday"),
                        rs.getInt("sunday"),
                        rs.getString("comment")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int add(BatchRun b) {
        String sql = "INSERT INTO batch_run(name, monday, tuesday, wednesday, thursday, friday, saturday, sunday, comment) " +
                "VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getName());
            ps.setInt(2, b.getMonday());
            ps.setInt(3, b.getTuesday());
            ps.setInt(4, b.getWednesday());
            ps.setInt(5, b.getThursday());
            ps.setInt(6, b.getFriday());
            ps.setInt(7, b.getSaturday());
            ps.setInt(8, b.getSunday());
            ps.setString(9, b.getComment());
            if (ps.executeUpdate() == 0) return -1;
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) return keys.getInt(1); }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM batch_run WHERE id=?";
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // Utility: build a random batch with durations 90..480 sec
    public BatchRun random(String name) {
        Random r = new Random();
        int lo = 90, hi = 480;
        return new BatchRun(0, name,
                r.nextInt(hi-lo+1)+lo, r.nextInt(hi-lo+1)+lo, r.nextInt(hi-lo+1)+lo,
                r.nextInt(hi-lo+1)+lo, r.nextInt(hi-lo+1)+lo, r.nextInt(hi-lo+1)+lo,
                r.nextInt(hi-lo+1)+lo, "Random sample");
    }
}
