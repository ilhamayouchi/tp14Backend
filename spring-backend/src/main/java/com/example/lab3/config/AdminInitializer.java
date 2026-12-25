package com.example.lab3.config;

import com.example.lab3.model.User;
import com.example.lab3.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {
    @Bean
    CommandLineRunner createAdmin(UserRepository repo, PasswordEncoder encoder,
                                  @Value("${app.admin.username}") String username,
                                  @Value("${app.admin.password}") String password) {
        return args -> {
            if (!repo.existsByUsername(username)) {
                repo.save(new User(null, username, username + "@example.com",
                        encoder.encode(password), "ADMIN"));
            }
        };
    }
}
