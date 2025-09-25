package edu.ccrm.domain;

import java.time.LocalDateTime;

/**
 * Enrollment record connecting Student and Course with marks and timestamp.
 */
public class Enrollment {
    private final String courseCode;
    private final int studentId;
    private int marks = -1;
    private LocalDateTime enrolledAt;

    public Enrollment(int studentId, String courseCode) {
        this.studentId = studentId;
        this.courseCode = courseCode;
        this.enrolledAt = LocalDateTime.now();
    }

    public String getCourseCode() { return courseCode; }
    public int getStudentId() { return studentId; }
    public int getMarks() { return marks; }
    public void setMarks(int m) { this.marks = m; }
    public LocalDateTime getEnrolledAt() { return enrolledAt; }

    public Grade getGrade() {
        if (marks < 0) return Grade.F; // not set
        return Grade.fromMarks(marks);
    }

    @Override
    public String toString() {
        return String.format("Enrollment[student=%d, course=%s, marks=%d, grade=%s]", studentId, courseCode, marks, getGrade());
    }
}
