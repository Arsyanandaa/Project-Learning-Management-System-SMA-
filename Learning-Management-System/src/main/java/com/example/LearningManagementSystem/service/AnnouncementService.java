package com.example.LearningManagementSystem.service;

import com.example.LearningManagementSystem.entity.Announcement;
import com.example.LearningManagementSystem.entity.Course;
import com.example.LearningManagementSystem.entity.User;
import com.example.LearningManagementSystem.repository.AnnouncementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementRepository announcementRepository;

    public void createAnnouncement(Announcement announcement) {
        announcementRepository.save(announcement);
    }

    public List<Announcement> findAnnouncementsByCourse(Course course) {
        return announcementRepository.findByCourseOrderByCreatedAtDesc(course);
    }

    public List<Announcement> findAnnouncementsForStudent(User student, List<Course> studentCourses) {
        // Find announcements from all courses the student is enrolled in
        if (studentCourses.isEmpty())
            return List.of();
        return announcementRepository.findByCourseInOrderByCreatedAtDesc(studentCourses);
    }
}
