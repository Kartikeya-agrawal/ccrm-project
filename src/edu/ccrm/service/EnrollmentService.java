package edu.ccrm.service;

import edu.ccrm.domain.*;
import edu.ccrm.domain.exceptions.*;

import java.util.Objects;

/**
 * EnrollmentService handles enroll/unenroll and record marks.
 * Demonstrates custom exceptions, basic business rules.
 */
public class EnrollmentService {
    private static EnrollmentService instance;
    private StudentService studentService = StudentService.getInstance();
    private CourseService courseService = CourseService.getInstance();
    private static final int MAX_CREDITS_PER_SEM = 18;

    private EnrollmentService() { }

    public static synchronized EnrollmentService getInstance() {
        if (instance == null) instance = new EnrollmentService();
        return instance;
    }

    public void enroll(int studentId, String courseCode) {
        try {
            Student s = studentService.findById(studentId).orElseThrow(() -> new IllegalArgumentException("Student not found"));
            Course c = courseService.findByCode(courseCode).orElseThrow(() -> new IllegalArgumentException("Course not found"));
            if (s.getEnrollments().containsKey(courseCode)) throw new DuplicateEnrollmentException("Already enrolled");
            // simple credit check (sum of credits)
            int total = s.getEnrollments().values().stream().mapToInt(en -> {
                return courseService.findByCode(en.getCourseCode()).map(Course::getCredits).orElse(0);
            }).sum();
            if (total + c.getCredits() > MAX_CREDITS_PER_SEM) throw new MaxCreditLimitExceededException("Max credits exceeded");
            Enrollment e = new Enrollment(studentId, courseCode);
            s.getEnrollments().put(courseCode, e);
            System.out.println("Enrolled: " + s.getFullName() + " -> " + c.getCode());
        } catch (DuplicateEnrollmentException | MaxCreditLimitExceededException ex) {
            System.out.println("Enrollment error: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    public void recordMarks(int studentId, String courseCode, int marks) {
        Student s = studentService.findById(studentId).orElse(null);
        if (s == null) { System.out.println("Student not found"); return; }
        Enrollment e = s.getEnrollments().get(courseCode);
        if (e == null) { System.out.println("Enrollment not found"); return; }
        e.setMarks(marks);
        System.out.println("Recorded marks: " + marks + " for " + s.getFullName());
    }
}
