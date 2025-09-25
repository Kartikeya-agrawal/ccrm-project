package edu.ccrm.domain;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Student class demonstrates Builder, immutability for some values, and toString override.
 */
public class Student extends Person {
    public enum Status { ACTIVE, INACTIVE }
    private String regNo;
    private Status status;
    private Map<String, Enrollment> enrollments = new HashMap<>();

    private Student(Builder b) {
        this.id = b.id;
        this.regNo = b.regNo;
        this.fullName = b.fullName;
        this.email = b.email;
        this.status = b.status;
        this.createdAt = b.createdAt != null ? b.createdAt : LocalDateTime.now();
    }

    public String getRegNo() { return regNo; }
    public Status getStatus() { return status; }
    public Map<String, Enrollment> getEnrollments() { return enrollments; }

    @Override
    public String role() { return "Student"; }

    @Override
    public String toString() {
        return String.format("Student[id=%d, regNo=%s, name=%s, email=%s, status=%s]", id, regNo, fullName, email, status);
    }

    public static class Builder {
        private static int counter = 100;
        private int id;
        private String regNo;
        private String fullName;
        private String email;
        private Status status = Status.ACTIVE;
        private LocalDateTime createdAt;

        public Builder() { this.id = ++counter; }
        public Builder regNo(String r) { this.regNo = r; return this; }
        public Builder fullName(String n) { this.fullName = n; return this; }
        public Builder email(String e) { this.email = e; return this; }
        public Builder status(Status s) { this.status = s; return this; }
        public Builder createdAt(LocalDateTime t) { this.createdAt = t; return this; }
        public Student build() {
            // simple validation
            if (regNo == null) regNo = "REG" + id;
            Student s = new Student(this);
            s.id = this.id;
            return s;
        }
    }
}
