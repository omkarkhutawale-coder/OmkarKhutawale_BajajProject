package com.finserve.customerservice.dto;

import com.finserve.customerservice.entity.Customer;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class CustomerDto {
    private CustomerDto() {}

    public record CustomerRequest(
            @NotBlank(message = "Full name is required")
            @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Email must be valid")
            String email,

            @NotBlank(message = "Phone number is required")
            @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
            String phone,

            @NotBlank(message = "City is required")
            @Size(max = 100, message = "City must be at most 100 characters")
            String city
    ) {}

    public record CustomerResponse(
            Long id,
            String fullName,
            String email,
            String phone,
            String city,
            LocalDateTime createdAt
    ) {
        public static CustomerResponse from(Customer c) {
            return new CustomerResponse(c.getId(), c.getFullName(), c.getEmail(), c.getPhone(), c.getCity(), c.getCreatedAt());
        }
    }
}
