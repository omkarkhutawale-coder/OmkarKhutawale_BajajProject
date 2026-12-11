package com.finserve.loanservice.controller;

import com.finserve.loanservice.dto.LoanDto.LoanRequest;
import com.finserve.loanservice.dto.LoanDto.LoanResponse;
import com.finserve.loanservice.security.JwtPrincipal;
import com.finserve.loanservice.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@CrossOrigin(origins = "http://localhost:4200")
public class LoanController {
    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @GetMapping
    public List<LoanResponse> all(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof JwtPrincipal p && !p.isAdmin()) {
            if (p.customerId() == null) {
                return List.of();
            }
            return service.findByCustomerId(p.customerId());
        }
        return service.findAll();
    }

    @GetMapping("/{id}")
    public LoanResponse one(@PathVariable Long id, Authentication authentication) {
        LoanResponse loan = service.findById(id);
        if (authentication != null && authentication.getPrincipal() instanceof JwtPrincipal p && !p.isAdmin()) {
            if (!loan.customerId().equals(p.customerId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied to this loan application");
            }
        }
        return loan;
    }

    @GetMapping("/customer/{customerId}")
    public List<LoanResponse> byCustomer(@PathVariable Long customerId, Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof JwtPrincipal p && !p.isAdmin()) {
            if (!customerId.equals(p.customerId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied to another customer's loans");
            }
        }
        return service.findByCustomerId(customerId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponse create(@Valid @RequestBody LoanRequest item, Authentication authentication) {
        Long targetCustomerId = item.customerId();
        if (authentication != null && authentication.getPrincipal() instanceof JwtPrincipal p && !p.isAdmin()) {
            if (p.customerId() == null) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Customer profile not linked to this account");
            }
            targetCustomerId = p.customerId();
        }
        return service.create(targetCustomerId, item);
    }

    @PatchMapping("/{id}/decision")
    @PreAuthorize("hasRole('ADMIN')")
    public LoanResponse decision(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication
    ) {
        String reviewer = authentication != null ? authentication.getName() : "admin";
        if (authentication != null && authentication.getPrincipal() instanceof JwtPrincipal p) {
            reviewer = p.email();
        }
        return service.decide(id, status, reviewer);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
