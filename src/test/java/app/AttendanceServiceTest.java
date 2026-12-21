package app;

import app.db.Database;
import app.model.Attendance;
import app.repository.AttendanceRepository;
import app.service.AttendanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttendanceServiceTest {

    @TempDir
    Path tempDir;

    AttendanceService service;

    @BeforeEach
    void setUp() throws Exception {
        Database database = new Database(tempDir.resolve("test.db"));
        database.initialize();
        service = new AttendanceService(new AttendanceRepository(database));
    }

    @Test
    void clockInAndOutCalculatesWorkedTime() throws Exception {
        service.clockIn(LocalDateTime.of(2026, 1, 5, 9, 0));
        Attendance attendance = service.clockOut(LocalDateTime.of(2026, 1, 5, 17, 30));

        assertTrue(attendance.isClockedOut());
        assertEquals(510, attendance.workedMinutes());
        assertEquals("8時間30分", service.formatWorkedTime(attendance));
    }

    @Test
    void cannotClockInTwice() throws Exception {
        service.clockIn(LocalDateTime.of(2026, 1, 5, 9, 0));

        assertThrows(IllegalStateException.class,
                () -> service.clockIn(LocalDateTime.of(2026, 1, 5, 10, 0)));
    }

    @Test
    void cannotClockOutBeforeClockIn() {
        assertThrows(IllegalStateException.class,
                () -> service.clockOut(LocalDateTime.of(2026, 1, 5, 17, 30)));
    }

    @Test
    void cannotClockOutTwice() throws Exception {
        service.clockIn(LocalDateTime.of(2026, 1, 5, 9, 0));
        service.clockOut(LocalDateTime.of(2026, 1, 5, 17, 30));

        assertThrows(IllegalStateException.class,
                () -> service.clockOut(LocalDateTime.of(2026, 1, 5, 18, 0)));
    }
}
