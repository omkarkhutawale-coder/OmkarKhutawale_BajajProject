package com.finserve.authservice.config;

import com.finserve.authservice.entity.Role;
import com.finserve.authservice.entity.User;
import com.finserve.authservice.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(UserRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (!repo.existsByEmailIgnoreCase("admin@finserve.com")) {
                User admin = new User();
                admin.setFullName("FinServe Admin");
                admin.setEmail("admin@finserve.com");
                admin.setPassword(encoder.encode("Admin@123"));
                admin.setRole(Role.ROLE_ADMIN);
                repo.save(admin);
            }
            if (!repo.existsByEmailIgnoreCase("asha@example.com")) {
                User customer = new User();
                customer.setFullName("Asha Patil");
                customer.setEmail("asha@example.com");
                customer.setPassword(encoder.encode("User@123"));
                customer.setRole(Role.ROLE_CUSTOMER);
                customer.setCustomerId(1L);
                repo.save(customer);
            }
        };
    }
}
