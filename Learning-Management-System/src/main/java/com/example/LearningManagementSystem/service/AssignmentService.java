package com.example.LearningManagementSystem.service;

import com.example.LearningManagementSystem.entity.Assignment;
import com.example.LearningManagementSystem.entity.Course;
import com.example.LearningManagementSystem.entity.Submission;
import com.example.LearningManagementSystem.entity.User;
import com.example.LearningManagementSystem.repository.AssignmentRepository;
import com.example.LearningManagementSystem.repository.CourseRepository;
import com.example.LearningManagementSystem.repository.SubmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AssignmentService {

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Value("${spring.servlet.multipart.location}") // Hack: use property or default
    private String uploadDir = "uploads/";

    // --- Assignment Logic ---

    public List<Assignment> findAssignmentsByCourseId(Long courseId) {
        Course course = courseRepository.findById(courseId).orElseThrow();
        return assignmentRepository.findByCourse(course);
    }

    public Assignment findAssignmentById(Long id) {
        return assignmentRepository.findById(id).orElseThrow();
    }

    public void saveAssignment(Assignment assignment) {
        assignmentRepository.save(assignment);
    }

    public void deleteAssignment(Long id) {
        assignmentRepository.deleteById(id);
    }

    // --- Submission Logic ---

    public Submission submitAssignment(Long assignmentId, User student, MultipartFile file) throws IOException {
        Assignment assignment = findAssignmentById(assignmentId);

        Optional<Submission> existing = submissionRepository.findByAssignmentAndStudent(assignment, student);
        Submission submission = existing.orElse(new Submission());

        if (submission.getId() == null) {
            submission.setAssignment(assignment);
            submission.setStudent(student);
        }

        if (file != null && !file.isEmpty()) {
            String fileName = StringUtils.cleanPath(file.getOriginalFilename());
            String uniqueFileName = UUID.randomUUID().toString() + "_" + fileName;

            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            try (var inputStream = file.getInputStream()) {
                Path filePath = uploadPath.resolve(uniqueFileName);
                Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
                submission.setFileUrl(uniqueFileName);
            }
        }

        submission.setSubmittedAt(LocalDateTime.now());
        return submissionRepository.save(submission);
    }

    public List<Submission> findSubmissionsByAssignmentId(Long assignmentId) {
        Assignment assignment = findAssignmentById(assignmentId);
        return submissionRepository.findByAssignment(assignment);
    }

    public void gradeSubmission(Long submissionId, Integer grade, String notes) {
        Submission submission = submissionRepository.findById(submissionId).orElseThrow();
        submission.setGrade(grade);
        submission.setNotes(notes);
        submissionRepository.save(submission);
    }

    public Optional<Submission> findSubmissionByAssignmentAndStudent(Long assignmentId, User student) {
        Assignment assignment = findAssignmentById(assignmentId);
        return submissionRepository.findByAssignmentAndStudent(assignment, student);
    }
}
