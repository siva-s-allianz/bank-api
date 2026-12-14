package com.siva.bank_api.config;

import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.siva.bank_api.model.UserEntity;
import com.siva.bank_api.repository.UserRepository;

@Configuration
public class UserDataInitializer {

    @Bean
    public CommandLineRunner initializeUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${bank.security.user-password}") String userPassword,
            @Value("${bank.security.admin-password}") String adminPassword) {

        return args -> {

            if (!userRepository.existsByUsername("siva")) {

                UserEntity user = new UserEntity(
                        "siva",
                        passwordEncoder.encode(userPassword),
                        Set.of("USER")
                );

                userRepository.save(user);
                System.out.println("Initial user created: siva");
            }

            if (!userRepository.existsByUsername("admin")) {

                UserEntity admin = new UserEntity(
                        "admin",
                        passwordEncoder.encode(adminPassword),
                        Set.of("ADMIN", "USER")
                );

                userRepository.save(admin);
                System.out.println("Initial admin created: admin");
            }
        };
    }
}