package com.finserve.customerservice.config;

import com.finserve.customerservice.entity.Customer;
import com.finserve.customerservice.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedDefaultCustomer(CustomerRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                Customer c = new Customer();
                c.setFullName("Asha Patil");
                c.setEmail("asha@example.com");
                c.setPhone("9876543210");
                c.setCity("Pune");
                repo.save(c);
            }
        };
    }
}
