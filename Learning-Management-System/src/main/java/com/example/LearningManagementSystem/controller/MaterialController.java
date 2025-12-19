package com.example.LearningManagementSystem.controller;

import com.example.LearningManagementSystem.entity.Course;
import com.example.LearningManagementSystem.entity.Material;
import com.example.LearningManagementSystem.entity.User;
import com.example.LearningManagementSystem.repository.UserRepository;
import com.example.LearningManagementSystem.service.CourseService;
import com.example.LearningManagementSystem.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller

public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseService courseService;

    @PostMapping("/guru/materials/create")
    public String addMaterial(@RequestParam Long courseId,
            @RequestParam String title,
            @RequestParam(required = false) String content,
            @RequestParam(value = "file", required = false) MultipartFile file) throws IOException {

        Course course = courseService.findById(courseId).orElseThrow();

        Material material = new Material();
        material.setTitle(title);
        material.setContent(content);
        material.setCourse(course);

        materialService.saveMaterial(material, file);

        return "redirect:/guru/courses/view/" + courseId;
    }

    @GetMapping("/guru/materials/delete/{id}")
    public String deleteMaterial(@PathVariable Long id) {
        Material material = materialService.findById(id);
        Long courseId = material.getCourse().getId();
        materialService.deleteMaterial(id);
        return "redirect:/guru/courses/view/" + courseId;
    }

    @PostMapping("/siswa/materials/complete")
    public String markMaterialComplete(@RequestParam Long materialId, @RequestParam Long courseId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userRepository.findByUsername(auth.getName()).orElseThrow();

        materialService.markAsCompleted(materialId, currentUser);

        return "redirect:/siswa/courses/view/" + courseId;
    }
}
