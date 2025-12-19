package com.example.LearningManagementSystem.controller;

import com.example.LearningManagementSystem.entity.Course;
import com.example.LearningManagementSystem.entity.Material;
import com.example.LearningManagementSystem.entity.Role;
import com.example.LearningManagementSystem.entity.User;
import com.example.LearningManagementSystem.repository.UserRepository;
import com.example.LearningManagementSystem.service.CourseService;
import com.example.LearningManagementSystem.service.MaterialService;
import com.example.LearningManagementSystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MaterialService materialService;

    // --- Admin/Guru: Manage Courses ---

    @GetMapping({ "/admin/courses", "/guru/courses" })
    public String listCourses(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByUsername(auth.getName()).orElseThrow();

        if (currentUser.getRole() == Role.ADMIN) {
            model.addAttribute("courses", courseService.findAllCourses());
        } else if (currentUser.getRole() == Role.GURU) {
            model.addAttribute("courses", courseService.findCoursesByTeacher(currentUser));
        }
        return "course/list";
    }

    @GetMapping("/guru/courses/new")
    public String createCourseForm(Model model) {
        model.addAttribute("course", new Course());
        return "course/form";
    }

    @PostMapping("/guru/courses/save")
    public String saveCourse(@ModelAttribute Course course) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByUsername(auth.getName()).orElseThrow();

        if (course.getId() == null) {
            course.setTeacher(currentUser);
        } else {
            // Logic to preserve teacher or ensure permission
        }

        courseService.saveCourse(course);
        return "redirect:/guru/courses";
    }

    @GetMapping("/guru/courses/edit/{id}")
    public String editCourseForm(@PathVariable Long id, Model model) {
        model.addAttribute("course", courseService.findById(id).orElseThrow());
        return "course/form";
    }

    @GetMapping("/guru/courses/delete/{id}")
    public String deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return "redirect:/guru/courses";
    }

    @GetMapping({ "/guru/courses/view/{id}", "/admin/courses/view/{id}" })
    public String viewCourse(@PathVariable Long id, Model model) {
        Course course = courseService.findById(id).orElseThrow();
        model.addAttribute("course", course);
        model.addAttribute("materials", materialService.findMaterialsByCourseId(id));

        // Enrollment Data
        List<User> allStudents = userService.findUsersByRole(Role.SISWA);
        // Exclude enrolled
        List<User> availableStudents = allStudents.stream()
                .filter(s -> !course.getStudents().contains(s))
                .collect(Collectors.toList());

        model.addAttribute("availableStudents", availableStudents);

        return "course/view";
    }

    @PostMapping("/guru/courses/enroll")
    public String enrollStudent(@RequestParam Long courseId, @RequestParam Long studentId) {
        User student = userService.findById(studentId).orElseThrow();
        courseService.enrollStudent(courseId, student);
        return "redirect:/guru/courses/view/" + courseId;
    }

    // --- Student: My Courses ---
    @GetMapping("/siswa/courses")
    public String listStudentCourses(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByUsername(auth.getName()).orElseThrow();
        model.addAttribute("courses", courseService.findCoursesByStudent(currentUser));
        return "course/student_list";
    }

    @GetMapping("/siswa/courses/view/{id}")
    public String viewStudentCourse(@PathVariable Long id, Model model) {
        Course course = courseService.findById(id).orElseThrow();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByUsername(auth.getName()).orElseThrow();

        // Security check: is enrolled?
        if (!course.getStudents().contains(currentUser)) {
            return "redirect:/dashboard?error=not_enrolled";
        }

        List<Material> materials = materialService.findMaterialsByCourseId(id);
        model.addAttribute("course", course);
        model.addAttribute("materials", materials);

        // Optimize this later, N+1 queries here but ok for small data
        java.util.Map<Long, Boolean> progressMap = new java.util.HashMap<>();
        for (Material m : materials) {
            progressMap.put(m.getId(), materialService.isCompleted(m.getId(), currentUser));
        }
        model.addAttribute("progressMap", progressMap);

        return "course/student_view";
    }
}
