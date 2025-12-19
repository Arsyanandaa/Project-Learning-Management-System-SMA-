package com.example.LearningManagementSystem.controller;

import com.example.LearningManagementSystem.entity.Course;
import com.example.LearningManagementSystem.entity.Role;
import com.example.LearningManagementSystem.entity.User;
import com.example.LearningManagementSystem.repository.UserRepository;
import com.example.LearningManagementSystem.service.AnnouncementService;
import com.example.LearningManagementSystem.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseService courseService;

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByUsername(auth.getName()).orElseThrow();
        model.addAttribute("user", currentUser);

        if (currentUser.getRole() == Role.GURU) {
            List<Course> courses = courseService.findCoursesByTeacher(currentUser);
            model.addAttribute("courses", courses);
            int studentCount = courses.stream().mapToInt(c -> c.getStudents().size()).sum();
            model.addAttribute("studentCount", studentCount);
        } else if (currentUser.getRole() == Role.SISWA) {
            List<Course> courses = courseService.findCoursesByStudent(currentUser);
            model.addAttribute("courses", courses);
            model.addAttribute("announcements", announcementService.findAnnouncementsForStudent(currentUser, courses));
        } else if (currentUser.getRole() == Role.ADMIN) {
            model.addAttribute("userCount", userRepository.count());
        }

        return "dashboard";
    }

}
