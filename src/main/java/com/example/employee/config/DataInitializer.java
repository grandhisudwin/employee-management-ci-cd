
package com.example.employee.config;

import com.example.employee.model.AppUser;
import com.example.employee.model.AdminProfile;
import com.example.employee.repository.AppUserRepository;
import com.example.employee.repository.AdminProfileRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeData(
            AppUserRepository appUserRepository,
            AdminProfileRepository adminProfileRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // Create default Admin login
            if (!appUserRepository.existsById("admin")) {

                AppUser admin = new AppUser(
                        "admin",
                        passwordEncoder.encode("Admin@2026"),
                        "ADMIN",
                        null
                );

                appUserRepository.save(admin);

                System.out.println("Default Admin account created!");
            }

            // Create default Admin profile
            if (!adminProfileRepository.existsById("admin")) {

                AdminProfile adminProfile = new AdminProfile(
                        "admin",
                        "Administrator",
                        "admin@gmail.com",
                        "9876543210"
                );

                adminProfileRepository.save(adminProfile);

                System.out.println("Default Admin profile created!");
            }
        };
    }
}
