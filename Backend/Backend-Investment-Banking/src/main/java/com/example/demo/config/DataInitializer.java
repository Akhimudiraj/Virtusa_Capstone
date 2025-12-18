package com.example.demo.config;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
	
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Value("${app.default-admin-username}")
    private String adminUsername;
    
    @Value("${app.default-admin-password}")
    private String adminPassword;
    
    @Value("${app.default-admin-email}")
    private String adminEmail;
    
    @Override
    public void run(String... args) throws Exception {
        // Create admin user if not exists
        if (!userRepository.existsByUsername(adminUsername)) {
            User admin = new User();
            admin.setUsername(adminUsername);
            admin.setEmail(adminEmail);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setFirstName("System");
            admin.setLastName("Administrator");
            admin.setRole(User.Role.ADMIN);
            admin.setIsActive(true);
            admin.setDepartment("Administration");
            
            userRepository.save(admin);
            System.out.println("Default admin user created: " + adminUsername);
        }
        
        // Create sample users for testing
        createSampleUsers();
    }
    
    private void createSampleUsers() {
        String[][] sampleUsers = {
            {"banker1", "banker1@dealpipeline.com", "Banker123", "John", "Doe", "USER", "M&A"},
            {"banker2", "banker2@dealpipeline.com", "Banker123", "Jane", "Smith", "USER", "Equity"},
            {"analyst1", "analyst1@dealpipeline.com", "Analyst123", "Bob", "Johnson", "USER", "Research"}
        };
        
        for (String[] userData : sampleUsers) {
            if (!userRepository.existsByUsername(userData[0])) {
                User user = new User();
                user.setUsername(userData[0]);
                user.setEmail(userData[1]);
                user.setPasswordHash(passwordEncoder.encode(userData[2]));
                user.setFirstName(userData[3]);
                user.setLastName(userData[4]);
                user.setRole(User.Role.valueOf(userData[5]));
                user.setIsActive(true);
                user.setDepartment(userData[6]);
                
                userRepository.save(user);
            }
        }
    }

}
