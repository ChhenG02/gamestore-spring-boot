
package com.gamestore.config;

import com.gamestore.users.entity.*;
import com.gamestore.users.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
@Profile("dev")
public class DevDataSeeder {

    @Bean
    CommandLineRunner seedAdmin(
        UserRepository userRepository,
        @Value("${SEED_ADMIN_PASSWORD}") String password
    ) {
        return args -> {

            String email = "admin@gamestore.com";

            if (userRepository.existsByEmail(email)) {
                System.out.println("Admin already exists.");
                return;
            }

            BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

            User admin = new User(
                "GameStore Admin",
                email,
                encoder.encode(password),
                UserRole.ADMIN,
                UserStatus.ACTIVE
            );

            userRepository.save(admin);

            System.out.println("Initial admin created!");
        };
    }
}
