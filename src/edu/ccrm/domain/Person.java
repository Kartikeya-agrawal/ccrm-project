package edu.ccrm.domain;

import java.time.LocalDateTime;

/**
 * Abstract Person showing abstraction and inheritance.
 */
public abstract class Person {
    protected int id;
    protected String fullName;
    protected String email;
    protected LocalDateTime createdAt;

    public Person() { this.createdAt = LocalDateTime.now(); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public abstract String role();
}
