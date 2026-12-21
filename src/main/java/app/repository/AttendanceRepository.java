package app.repository;

import app.db.Database;
import app.model.Attendance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public final class AttendanceRepository {

    private final Database database;

    public AttendanceRepository(Database database) {
        this.database = database;
    }

    public Optional<Attendance> findByDate(LocalDate workDate) throws SQLException {
        String sql = "SELECT work_date, clock_in, clock_out FROM attendance WHERE work_date = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, workDate.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                String clockOut = rs.getString("clock_out");
                return Optional.of(new Attendance(
                        LocalDate.parse(rs.getString("work_date")),
                        LocalDateTime.parse(rs.getString("clock_in")),
                        clockOut == null ? null : LocalDateTime.parse(clockOut)));
            }
        }
    }

    public void insert(Attendance attendance) throws SQLException {
        String sql = "INSERT INTO attendance (work_date, clock_in, clock_out) VALUES (?, ?, ?)";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, attendance.workDate().toString());
            stmt.setString(2, attendance.clockIn().toString());
            stmt.setString(3, attendance.clockOut() == null ? null : attendance.clockOut().toString());
            stmt.executeUpdate();
        }
    }

    public void updateClockOut(LocalDate workDate, LocalDateTime clockOut) throws SQLException {
        String sql = "UPDATE attendance SET clock_out = ? WHERE work_date = ?";
        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, clockOut.toString());
            stmt.setString(2, workDate.toString());
            stmt.executeUpdate();
        }
    }
}
