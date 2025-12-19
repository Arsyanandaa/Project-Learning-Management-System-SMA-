package com.example.LearningManagementSystem.repository;

import com.example.LearningManagementSystem.entity.Assignment;
import com.example.LearningManagementSystem.entity.Submission;
import com.example.LearningManagementSystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAssignment(Assignment assignment);

    Optional<Submission> findByAssignmentAndStudent(Assignment assignment, User student);
}
