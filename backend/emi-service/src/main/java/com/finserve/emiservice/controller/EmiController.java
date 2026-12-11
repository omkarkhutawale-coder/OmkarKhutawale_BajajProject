package com.finserve.emiservice.controller;

import com.finserve.emiservice.dto.EmiDto.EmiPlanRequest;
import com.finserve.emiservice.dto.EmiDto.EmiPlanResponse;
import com.finserve.emiservice.security.JwtPrincipal;
import com.finserve.emiservice.service.EmiPlanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/emis")
@CrossOrigin(origins = "http://localhost:4200")
public class EmiController {
    private final EmiPlanService service;

    public EmiController(EmiPlanService s) {
        service = s;
    }

    @GetMapping
    public List<EmiPlanResponse> all(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof JwtPrincipal p && !p.isAdmin()) {
            if (p.customerId() == null) {
                return List.of();
            }
            return service.byCustomer(p.customerId());
        }
        return service.all();
    }

    @GetMapping("/{id}")
    public EmiPlanResponse one(@PathVariable Long id, Authentication authentication) {
        EmiPlanResponse plan = service.find(id);
        enforceOwnership(plan, authentication);
        return plan;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public EmiPlanResponse create(@Valid @RequestBody EmiPlanRequest p) {
        return service.create(p);
    }

    @GetMapping("/loan/{loanId}")
    public EmiPlanResponse byLoan(@PathVariable Long loanId, Authentication authentication) {
        EmiPlanResponse plan = service.byLoan(loanId);
        enforceOwnership(plan, authentication);
        return plan;
    }

    @PatchMapping("/{id}/pay")
    public EmiPlanResponse pay(@PathVariable Long id, Authentication authentication) {
        boolean isAdmin = true;
        Long customerId = null;
        if (authentication != null && authentication.getPrincipal() instanceof JwtPrincipal p) {
            isAdmin = p.isAdmin();
            customerId = p.customerId();
        }
        return service.pay(id, customerId, isAdmin);
    }

    private void enforceOwnership(EmiPlanResponse plan, Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof JwtPrincipal p && !p.isAdmin()) {
            if (plan.customerId() == null || !plan.customerId().equals(p.customerId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied to this EMI plan");
            }
        }
    }
}
