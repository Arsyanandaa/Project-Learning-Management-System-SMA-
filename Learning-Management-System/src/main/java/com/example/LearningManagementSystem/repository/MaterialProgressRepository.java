package com.example.LearningManagementSystem.repository;

import com.example.LearningManagementSystem.entity.Material;
import com.example.LearningManagementSystem.entity.MaterialProgress;
import com.example.LearningManagementSystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialProgressRepository extends JpaRepository<MaterialProgress, Long> {
    Optional<MaterialProgress> findByMaterialAndStudent(Material material, User student);

    List<MaterialProgress> findByStudent(User student);
}
