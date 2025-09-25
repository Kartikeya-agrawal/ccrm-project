package edu.ccrm.cli;

import edu.ccrm.config.AppConfig;
import edu.ccrm.service.*;
import edu.ccrm.io.ImportExportService;
import edu.ccrm.io.BackupService;
import edu.ccrm.domain.*;
import edu.ccrm.util.RecursionUtils;

import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.Optional;

/**
 * Student-style main CLI for CCRM.
 * Demonstrates menu, switch, loops and labeled jump.
 */
public class Main {
    public static void main(String[] args) {
        AppConfig.getInstance(); // load config (Singleton)
        StudentService studentService = StudentService.getInstance();
        CourseService courseService = CourseService.getInstance();
        EnrollmentService enrollmentService = EnrollmentService.getInstance();
        TranscriptService transcriptService = new TranscriptService();

        ImportExportService io = new ImportExportService();
        BackupService backup = new BackupService();

        Scanner sc = new Scanner(System.in);
        boolean running = true;
        while (running) {
            System.out.println("\n--- CCRM Menu ---");
            System.out.println("1. Manage Students"); System.out.println("2. Manage Courses");
            System.out.println("3. Enroll/Grades"); System.out.println("4. Import Data");
            System.out.println("5. Export Data"); System.out.println("6. Backup Exports");
            System.out.println("7. Show Backup Size (recursive)"); System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine();
            switch (choice) {
                case "1" -> manageStudents(sc, studentService);
                case "2" -> manageCourses(sc, courseService);
                case "3" -> manageEnrollments(sc, enrollmentService, transcriptService, studentService, courseService);
                case "4" -> io.importAll(Paths.get("data/students.csv"), Paths.get("data/courses.csv"), studentService, courseService);
                case "5" -> io.exportAll(studentService, courseService);
                case "6" -> backup.runBackup();
                case "7" -> {
                    Path p = backup.getLatestBackup().orElse(Paths.get("exports"));
                    System.out.println("Recursive size of: " + p);
                    long size = RecursionUtils.folderSize(p);
                    System.out.println("Total bytes: " + size);
                }
                case "0" -> { running = false; System.out.println("Exiting. Bye!"); }
                default -> System.out.println("Invalid choice.");
            }
        }
        sc.close();
    }

    private static void manageStudents(Scanner sc, StudentService svc) {
        loop:
        while (true) {
            System.out.println("\n-- Students --"); System.out.println("1. Add"); System.out.println("2. List"); System.out.println("3. Print Transcript"); System.out.println("0. Back"); System.out.print("Choose: ");
            String c = sc.nextLine();
            switch (c) {
                case "1" -> {
                    System.out.print("regNo: "); String reg = sc.nextLine();
                    System.out.print("fullName: "); String name = sc.nextLine();
                    System.out.print("email: "); String email = sc.nextLine();
                    Student s = new Student.Builder().regNo(reg).fullName(name).email(email).build();
                    svc.addStudent(s);
                    System.out.println("Added: " + s);
                }
                case "2" -> svc.listStudents().forEach(System.out::println);
                case "3" -> {
                    System.out.print("Enter student id: "); String id = sc.nextLine();
                    svc.findById(Integer.parseInt(id)).ifPresentOrElse(
                            st -> System.out.println(svc.transcriptString(st)),
                            () -> System.out.println("Not found.")
                    );
                }
                case "0" -> { break loop; }
                default -> System.out.println("Bad option");
            }
        }
    }

    private static void manageCourses(Scanner sc, CourseService svc) {
        while (true) {
            System.out.println("\n-- Courses --"); System.out.println("1. Add"); System.out.println("2. List"); System.out.println("0. Back"); System.out.print("Choose: ");
            String c = sc.nextLine();
            switch (c) {
                case "1" -> {
                    System.out.print("code: "); String code = sc.nextLine();
                    System.out.print("title: "); String title = sc.nextLine();
                    System.out.print("credits: "); int credits = Integer.parseInt(sc.nextLine());
                    System.out.print("instructor: "); String inst = sc.nextLine();
                    System.out.print("semester (SPRING,SUMMER,FALL): "); Semester sem = Semester.valueOf(sc.nextLine().toUpperCase());
                    System.out.print("department: "); String dept = sc.nextLine();
                    Course course = new Course.Builder(code).title(title).credits(credits).instructor(inst).semester(sem).department(dept).build();
                    svc.addCourse(course);
                    System.out.println("Added: " + course);
                }
                case "2" -> svc.listCourses().forEach(System.out::println);
                case "0" -> { return; }
                default -> System.out.println("Bad option");
            }
        }
    }

    private static void manageEnrollments(Scanner sc, EnrollmentService es, TranscriptService ts, StudentService ss, CourseService cs) {
        while (true) {
            System.out.println("\n-- Enrollment & Grades --"); System.out.println("1. Enroll"); System.out.println("2. Record Grade"); System.out.println("3. Print Transcript"); System.out.println("0. Back"); System.out.print("Choose: ");
            String c = sc.nextLine();
            switch (c) {
                case "1" -> {
                    System.out.print("studentId: "); int sid = Integer.parseInt(sc.nextLine());
                    System.out.print("courseCode: "); String code = sc.nextLine();
                    es.enroll(sid, code);
                }
                case "2" -> {
                    System.out.print("studentId: "); int sid = Integer.parseInt(sc.nextLine());
                    System.out.print("courseCode: "); String code = sc.nextLine();
                    System.out.print("marks (0-100): "); int marks = Integer.parseInt(sc.nextLine());
                    es.recordMarks(sid, code, marks);
                }
                case "3" -> {
                    System.out.print("studentId: "); int sid = Integer.parseInt(sc.nextLine());
                    ss.findById(sid).ifPresent(st -> System.out.println(ts.buildTranscript(st)));
                }
                case "0" -> { return; }
                default -> System.out.println("Bad option");
            }
        }
    }
}
