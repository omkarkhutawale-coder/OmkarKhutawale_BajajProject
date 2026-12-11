package com.finserve.customerservice.controller;

import com.finserve.customerservice.dto.CustomerDto.CustomerRequest;
import com.finserve.customerservice.dto.CustomerDto.CustomerResponse;
import com.finserve.customerservice.security.JwtPrincipal;
import com.finserve.customerservice.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:4200")
public class CustomerController {
    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<CustomerResponse> all() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CustomerResponse one(@PathVariable Long id, Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof JwtPrincipal p) {
            if (!p.isAdmin() && !id.equals(p.customerId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied to customer profile");
            }
        }
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponse create(@Valid @RequestBody CustomerRequest item) {
        return service.create(item);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponse update(@PathVariable Long id, @Valid @RequestBody CustomerRequest item) {
        return service.update(id, item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
