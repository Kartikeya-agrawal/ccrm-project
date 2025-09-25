package edu.ccrm.service;

import edu.ccrm.domain.Course;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * CourseService demonstrates Streams and search/filter functions.
 */
public class CourseService {
    private static CourseService instance;
    private Map<String, Course> courses = new ConcurrentHashMap<>();

    private CourseService() { }

    public static synchronized CourseService getInstance() {
        if (instance == null) instance = new CourseService();
        return instance;
    }

    public void addCourse(Course c) { courses.put(c.getCode(), c); }

    public List<Course> listCourses() { return new ArrayList<>(courses.values()); }

    public Optional<Course> findByCode(String code) { return Optional.ofNullable(courses.get(code)); }

    // example of a stream filter
    public List<Course> findByInstructor(String instructor) {
        return courses.values().stream().filter(c -> c.getInstructor().equalsIgnoreCase(instructor)).collect(Collectors.toList());
    }
}
