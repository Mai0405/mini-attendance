package app;

import app.db.Database;
import app.model.Attendance;
import app.repository.AttendanceRepository;
import app.service.AttendanceService;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.Scanner;

public final class Main {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    public static void main(String[] args) throws Exception {
        boolean demo = args.length > 0 && args[0].equals("demo");
        Database database = new Database(Path.of(demo ? "demo.db" : "attendance.db"));
        database.initialize();
        AttendanceService service = new AttendanceService(new AttendanceRepository(database));

        if (demo) {
            runDemo(service);
            return;
        }
        runMenu(service);
    }

    private static void runDemo(AttendanceService service) throws Exception {
        LocalDate sampleDate = LocalDate.of(2026, 1, 5);
        if (service.findByDate(sampleDate).isEmpty()) {
            service.clockIn(sampleDate.atTime(9, 0));
            service.clockOut(sampleDate.atTime(17, 30));
        }
        printAttendance(service, service.findByDate(sampleDate));
    }

    private static void runMenu(AttendanceService service) throws Exception {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println();
            System.out.println("1: 出勤する  2: 退勤する  3: 今日の記録  0: 終了");
            System.out.print("番号を選んでください: ");
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        Attendance attendance = service.clockIn(LocalDateTime.now());
                        System.out.println("出勤しました（" + attendance.clockIn().format(TIME) + "）。");
                    }
                    case "2" -> {
                        Attendance attendance = service.clockOut(LocalDateTime.now());
                        System.out.println("退勤しました（" + attendance.clockOut().format(TIME) + "）。");
                        System.out.println("今日の勤務時間: " + service.formatWorkedTime(attendance));
                    }
                    case "3" -> printAttendance(service, service.findByDate(LocalDate.now()));
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("番号が違います。");
                }
            } catch (Exception e) {
                System.out.println("エラー: " + e.getMessage());
            }
        }
    }

    private static void printAttendance(AttendanceService service, Optional<Attendance> result) {
        if (result.isEmpty()) {
            System.out.println("今日の記録はまだありません。");
            return;
        }
        Attendance attendance = result.get();
        System.out.println("日付: " + attendance.workDate());
        System.out.println("出勤: " + attendance.clockIn().format(TIME));
        System.out.println("退勤: " + (attendance.isClockedOut()
                ? attendance.clockOut().format(TIME)
                : "まだ"));
        System.out.println("勤務時間: " + service.formatWorkedTime(attendance));
    }
}
