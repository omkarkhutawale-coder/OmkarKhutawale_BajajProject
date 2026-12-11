package com.finserve.authservice.service;

import com.finserve.authservice.client.CustomerClient;
import com.finserve.authservice.dto.AuthDtos.*;
import com.finserve.authservice.entity.Role;
import com.finserve.authservice.entity.User;
import com.finserve.authservice.repository.UserRepository;
import com.finserve.authservice.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CustomerClient customerClient;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            CustomerClient customerClient
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.customerClient = customerClient;
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        return toAuthResponse(user);
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String normalizedEmail = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }

        Long customerId;
        try {
            String internalToken = "Bearer " + jwtService.generateInternalAdminToken();
            CustomerCreatedResponse created = customerClient.createCustomer(
                    internalToken,
                    new CustomerCreateRequest(req.fullName().trim(), normalizedEmail, req.phone().trim(), req.city().trim())
            );
            customerId = created.id();
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to create customer profile right now. Ensure customer-service is running."
            );
        }

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setRole(Role.ROLE_CUSTOMER);
        user.setCustomerId(customerId);

        User saved = userRepository.save(user);
        return toAuthResponse(saved);
    }

    public UserResponse me(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole().name(), user.getCustomerId());
    }

    private AuthResponse toAuthResponse(User user) {
        String token = jwtService.generateToken(user);
        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                user.getCustomerId(),
                jwtService.getExpirationMs()
        );
    }
}
