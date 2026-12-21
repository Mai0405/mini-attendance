package app.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record Attendance(
        LocalDate workDate,
        LocalDateTime clockIn,
        LocalDateTime clockOut) {

    public boolean isClockedOut() {
        return clockOut != null;
    }

    public long workedMinutes() {
        if (clockOut == null) {
            return 0;
        }
        return Duration.between(clockIn, clockOut).toMinutes();
    }
}
