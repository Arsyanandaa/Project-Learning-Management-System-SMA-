package com.example.LearningManagementSystem.service;

import com.example.LearningManagementSystem.entity.User;
import com.example.LearningManagementSystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> findUsersByRole(com.example.LearningManagementSystem.entity.Role role) {
        return userRepository.findByRole(role);
    }

    public User saveUser(User user) {
        // Only encode password if it's new or changed (simple check: if it doesn't look
        // like bcrypt hash)
        // Better approach: separate DTO or check if password field is not empty in edit
        // For simplified logic: always encode if not null/empty
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return userRepository.save(user);
    }

    // Setup for update where we might not want to change password
    public User updateUser(User user) {
        User existing = userRepository.findById(user.getId()).orElseThrow(() -> new RuntimeException("User not found"));
        existing.setName(user.getName());
        existing.setUsername(user.getUsername());
        existing.setRole(user.getRole());

        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            existing.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        return userRepository.save(existing);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
