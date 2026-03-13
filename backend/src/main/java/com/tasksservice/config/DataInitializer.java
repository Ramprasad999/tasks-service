package com.tasksservice.config;

import com.tasksservice.entity.Role;
import com.tasksservice.entity.User;
import com.tasksservice.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            createUserIfMissing(userRepository, passwordEncoder, "Admin User", "admin", "admin123", Role.ADMIN);
            createUserIfMissing(userRepository, passwordEncoder, "Manager One", "manager", "manager123", Role.MANAGER);
            createUserIfMissing(userRepository, passwordEncoder, "Regular User", "user", "user123", Role.USER);
        };
    }

    private void createUserIfMissing(UserRepository userRepository, PasswordEncoder passwordEncoder,
                                     String name, String username, String password, Role role) {
        if (userRepository.findByUsername(username).isEmpty()) {
            User user = new User();
            user.setName(name);
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(role);
            userRepository.save(user);
        }
    }
}
