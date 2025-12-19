package com.example.LearningManagementSystem.config;

import com.example.LearningManagementSystem.entity.Role;
import com.example.LearningManagementSystem.entity.User;
import com.example.LearningManagementSystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            if (userRepository.count() == 0) {
                // Admin
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setName("Administrator");
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);

                // Guru
                User guru = new User();
                guru.setUsername("guru");
                guru.setPassword(passwordEncoder.encode("guru123"));
                guru.setName("Pak Guru");
                guru.setRole(Role.GURU);
                userRepository.save(guru);

                // Siswa
                User siswa = new User();
                siswa.setUsername("siswa");
                siswa.setPassword(passwordEncoder.encode("siswa123"));
                siswa.setName("Andi Siswa");
                siswa.setRole(Role.SISWA);
                userRepository.save(siswa);

                System.out.println("Default users created: admin/admin123, guru/guru123, siswa/siswa123");
            }
        };
    }
}
