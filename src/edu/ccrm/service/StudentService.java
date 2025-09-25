package edu.ccrm.service;

import edu.ccrm.domain.Student;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Simple singleton StudentService demonstrating collections, streams and basic operations.
 */
public class StudentService {
    private static StudentService instance;
    private Map<Integer, Student> students = new ConcurrentHashMap<>();

    private StudentService() { }

    public static synchronized StudentService getInstance() {
        if (instance == null) instance = new StudentService();
        return instance;
    }

    public void addStudent(Student s) {
        students.put(s.getId(), s);
    }

    public List<Student> listStudents() {
        return students.values().stream().sorted(Comparator.comparing(Student::getId)).collect(Collectors.toList());
    }

    public Optional<Student> findById(int id) {
        return Optional.ofNullable(students.get(id));
    }

    public String transcriptString(Student s) {
        StringBuilder sb = new StringBuilder();
        sb.append(s.toString()).append("\n");
        s.getEnrollments().values().forEach(e -> sb.append(e).append("\n"));
        return sb.toString();
    }
}
