package edu.ccrm.service;

import edu.ccrm.domain.*;
import java.util.stream.Collectors;

/**
 * Transcript building demonstrates polymorphism and toString overrides.
 */
public class TranscriptService {
    public String buildTranscript(Student s) {
        StringBuilder sb = new StringBuilder();
        sb.append("Transcript for: ").append(s.getFullName()).append("\n");
        double totalPoints = 0; int totalCredits = 0;
        for (Enrollment e : s.getEnrollments().values()) {
            Course c = CourseService.getInstance().findByCode(e.getCourseCode()).orElse(null);
            int credits = c != null ? c.getCredits() : 0;
            Grade g = e.getGrade();
            sb.append(String.format("%s (%d credits) - Marks: %d - Grade: %s\n", e.getCourseCode(), credits, e.getMarks(), g));
            totalPoints += g.points() * credits;
            totalCredits += credits;
        }
        double gpa = totalCredits == 0 ? 0.0 : totalPoints / totalCredits;
        sb.append(String.format("GPA: %.2f\n", gpa));
        return sb.toString();
    }
}
