package edu.ccrm.domain;

/**
 * Instructor extends Person to show inheritance.
 */
public class Instructor extends Person {
    private String department;

    public Instructor() { }

    public String getDepartment() { return department; }
    public void setDepartment(String d) { this.department = d; }

    @Override
    public String role() { return "Instructor"; }

    @Override
    public String toString() {
        return String.format("Instructor[id=%d, name=%s, dept=%s]", id, fullName, department);
    }
}
