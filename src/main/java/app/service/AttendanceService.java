package app.service;

import app.model.Attendance;
import app.repository.AttendanceRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public final class AttendanceService {

    private final AttendanceRepository repository;

    public AttendanceService(AttendanceRepository repository) {
        this.repository = repository;
    }

    public Attendance clockIn(LocalDateTime now) throws SQLException {
        if (repository.findByDate(now.toLocalDate()).isPresent()) {
            throw new IllegalStateException("今日はもう出勤打刻済みです。");
        }
        Attendance attendance = new Attendance(now.toLocalDate(), now, null);
        repository.insert(attendance);
        return attendance;
    }

    public Attendance clockOut(LocalDateTime now) throws SQLException {
        Attendance attendance = repository.findByDate(now.toLocalDate())
                .orElseThrow(() -> new IllegalStateException("まだ出勤打刻がありません。"));
        if (attendance.isClockedOut()) {
            throw new IllegalStateException("今日はもう退勤打刻済みです。");
        }
        if (!now.isAfter(attendance.clockIn())) {
            throw new IllegalArgumentException("退勤時刻が出勤時刻より前です。");
        }
        repository.updateClockOut(attendance.workDate(), now);
        return new Attendance(attendance.workDate(), attendance.clockIn(), now);
    }

    public Optional<Attendance> findByDate(LocalDate workDate) throws SQLException {
        return repository.findByDate(workDate);
    }

    public String formatWorkedTime(Attendance attendance) {
        if (!attendance.isClockedOut()) {
            return "勤務中";
        }
        long minutes = attendance.workedMinutes();
        return (minutes / 60) + "時間" + (minutes % 60) + "分";
    }
}
