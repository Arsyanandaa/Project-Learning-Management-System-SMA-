package com.example.LearningManagementSystem.service;

import com.example.LearningManagementSystem.entity.Material;
import com.example.LearningManagementSystem.entity.MaterialProgress;
import com.example.LearningManagementSystem.entity.User;
import com.example.LearningManagementSystem.repository.MaterialRepository;
import com.example.LearningManagementSystem.repository.MaterialProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;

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
public class MaterialService {

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private MaterialProgressRepository materialProgressRepository;

    @Value("${spring.servlet.multipart.location:uploads/}")
    private String uploadDir;

    public List<Material> findMaterialsByCourseId(Long courseId) {
        return materialRepository.findByCourseId(courseId);
    }

    public void markAsCompleted(Long materialId, User student) {
        Material material = materialRepository.findById(materialId).orElseThrow();
        Optional<MaterialProgress> existing = materialProgressRepository.findByMaterialAndStudent(material, student);

        if (existing.isPresent()) {
            MaterialProgress mp = existing.get();
            if (!mp.isCompleted()) {
                mp.setCompleted(true);
                mp.setCompletedAt(LocalDateTime.now());
                materialProgressRepository.save(mp);
            }
        } else {
            MaterialProgress mp = new MaterialProgress();
            mp.setMaterial(material);
            mp.setStudent(student);
            mp.setCompleted(true);
            mp.setCompletedAt(LocalDateTime.now());
            materialProgressRepository.save(mp);
        }
    }

    public boolean isCompleted(Long materialId, User student) {
        Material material = materialRepository.findById(materialId).orElseThrow();
        return materialProgressRepository.findByMaterialAndStudent(material, student)
                .map(MaterialProgress::isCompleted)
                .orElse(false);
    }

    public Material saveMaterial(Material material, MultipartFile file) throws IOException {
        if (file != null && !file.isEmpty()) {
            String fileName = StringUtils.cleanPath(file.getOriginalFilename());
            // Generate unique name
            String uniqueFileName = UUID.randomUUID().toString() + "_" + fileName;

            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            try (var inputStream = file.getInputStream()) {
                Path filePath = uploadPath.resolve(uniqueFileName);
                Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
                material.setFileUrl(uniqueFileName);
            }
        }
        return materialRepository.save(material);
    }

    public Material findById(Long id) {
        return materialRepository.findById(id).orElseThrow();
    }

    public void deleteMaterial(Long id) {
        materialRepository.deleteById(id);
    }
}
