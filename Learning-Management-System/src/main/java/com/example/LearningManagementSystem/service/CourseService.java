package com.example.LearningManagementSystem.service;

import com.example.LearningManagementSystem.entity.Course;
import com.example.LearningManagementSystem.entity.User;
import com.example.LearningManagementSystem.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    public List<Course> findAllCourses() {
        return courseRepository.findAll();
    }

    public List<Course> findCoursesByTeacher(User teacher) {
        return courseRepository.findByTeacher(teacher);
    }

    public List<Course> findCoursesByStudent(User student) {
        return courseRepository.findByStudentsContaining(student);
    }

    public Optional<Course> findById(Long id) {
        return courseRepository.findById(id);
    }

    public Course saveCourse(Course course) {
        // Handle edit: preserve teacher if not set or verify owner
        if (course.getId() != null) {
            Course existing = courseRepository.findById(course.getId()).orElseThrow();
            // preserve teacher if input doesn't have it (likely form didn't send it)
            if (course.getTeacher() == null) {
                course.setTeacher(existing.getTeacher());
            }
        }
        return courseRepository.save(course);
    }

    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }

    public void enrollStudent(Long courseId, User student) {
        Course course = courseRepository.findById(courseId).orElseThrow();
        course.getStudents().add(student);
        courseRepository.save(course);
    }
}
