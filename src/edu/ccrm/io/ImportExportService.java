package edu.ccrm.io;

import edu.ccrm.service.*;
import edu.ccrm.domain.*;
import java.nio.file.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Import and export using NIO.2 and Streams.
 */
public class ImportExportService {

    public void importAll(Path studentsCsv, Path coursesCsv, StudentService ss, CourseService cs) {
        try {
            if (Files.exists(studentsCsv)) {
                Files.lines(studentsCsv).skip(1).map(line -> line.split(",")).forEach(cols -> {
                    try {
                        int id = Integer.parseInt(cols[0]);
                        String reg = cols[1];
                        String name = cols[2];
                        String email = cols[3];
                        Student s = new Student.Builder().regNo(reg).fullName(name).email(email).createdAt(LocalDateTime.now()).build();
                        // set id via reflection-like assignment (simple)
                        ss.addStudent(s);
                    } catch (Exception e) { /* ignore malformed */ }
                });
                System.out.println("Imported students from " + studentsCsv);
            }
            if (Files.exists(coursesCsv)) {
                Files.lines(coursesCsv).skip(1).map(line -> line.split(",")).forEach(cols -> {
                    try {
                        String code = cols[0];
                        String title = cols[1];
                        int credits = Integer.parseInt(cols[2]);
                        String instr = cols[3];
                        Semester sem = Semester.valueOf(cols[4].toUpperCase());
                        String dept = cols[5];
                        Course c = new Course.Builder(code).title(title).credits(credits).instructor(instr).semester(sem).department(dept).build();
                        cs.addCourse(c);
                    } catch (Exception e) { /* ignore malformed */ }
                });
                System.out.println("Imported courses from " + coursesCsv);
            }
        } catch (IOException e) {
            System.out.println("Import error: " + e.getMessage());
        }
    }

    public void exportAll(StudentService ss, CourseService cs) {
        try {
            Path out = AppConfigHolder.INSTANCE.getExportDir();
            // students
            Path sFile = out.resolve("students_export.csv");
            Files.writeString(sFile, "id,regNo,fullName,email,status,createdAt\n");
            for (var s : ss.listStudents()) {
                String line = String.format("%d,%s,%s,%s,%s,%s\n", s.getId(), s.getRegNo(), s.getFullName(), s.getEmail(), s.getStatus(), s.getCreatedAt());
                Files.writeString(sFile, line, java.nio.file.StandardOpenOption.APPEND);
            }
            // courses
            Path cFile = out.resolve("courses_export.csv");
            Files.writeString(cFile, "code,title,credits,instructor,semester,department\n");
            for (var c : cs.listCourses()) {
                String line = String.format("%s,%s,%d,%s,%s,%s\n", c.getCode(), c.getTitle(), c.getCredits(), c.getInstructor(), c.getSemester(), c.getDepartment());
                Files.writeString(cFile, line, java.nio.file.StandardOpenOption.APPEND);
            }
            System.out.println("Exported data to " + out);
        } catch (Exception e) {
            System.out.println("Export error: " + e.getMessage());
        }
    }

    // small holder to avoid circular dependency on AppConfig
    private static class AppConfigHolder {
        static final edu.ccrm.config.AppConfig INSTANCE = edu.ccrm.config.AppConfig.getInstance();
    }
}
