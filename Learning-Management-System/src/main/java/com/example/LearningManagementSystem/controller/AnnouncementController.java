package com.example.LearningManagementSystem.controller;

import com.example.LearningManagementSystem.entity.Announcement;
import com.example.LearningManagementSystem.entity.Course;
import com.example.LearningManagementSystem.service.AnnouncementService;
import com.example.LearningManagementSystem.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @Autowired
    private CourseService courseService;

    @PostMapping("/guru/announcements/create")
    public String createAnnouncement(@RequestParam Long courseId, @RequestParam String content) {
        Course course = courseService.findById(courseId).orElseThrow();

        Announcement announcement = new Announcement();
        announcement.setContent(content);
        announcement.setCourse(course);

        announcementService.createAnnouncement(announcement);

        return "redirect:/guru/courses/view/" + courseId;
    }
}
