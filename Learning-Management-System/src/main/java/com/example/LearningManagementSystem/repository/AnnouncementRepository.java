package com.example.LearningManagementSystem.repository;

import com.example.LearningManagementSystem.entity.Announcement;
import com.example.LearningManagementSystem.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findByCourseOrderByCreatedAtDesc(Course course);

    List<Announcement> findByCourseInOrderByCreatedAtDesc(List<Course> courses);
}
