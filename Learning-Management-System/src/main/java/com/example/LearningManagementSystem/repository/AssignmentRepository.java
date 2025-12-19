package com.example.LearningManagementSystem.repository;

import com.example.LearningManagementSystem.entity.Assignment;
import com.example.LearningManagementSystem.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByCourse(Course course);
}
