package com.finserve.loanservice.controller;

import com.finserve.loanservice.dto.LoanDto.LoanRequest;
import com.finserve.loanservice.dto.LoanDto.LoanResponse;
import com.finserve.loanservice.entity.LoanStatus;
import com.finserve.loanservice.exception.GlobalExceptionHandler;
import com.finserve.loanservice.security.JwtAuthenticationFilter;
import com.finserve.loanservice.security.SecurityConfig;
import com.finserve.loanservice.service.LoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoanController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, GlobalExceptionHandler.class})
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoanService service;

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void applyValidLoanReturns201Pending() throws Exception {
        var saved = new LoanResponse(1L, 1L, new BigDecimal("150000.00"), new BigDecimal("12.00"), 24, "Personal", LoanStatus.PENDING, null, null, LocalDateTime.now());
        when(service.create(eq(1L), any(LoanRequest.class))).thenReturn(saved);

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":1,\"principalAmount\":150000,\"annualInterestRate\":12,\"tenureMonths\":24,\"purpose\":\"Personal\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void negativePrincipalReturns400() throws Exception {
        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":1,\"principalAmount\":-500,\"annualInterestRate\":12,\"tenureMonths\":24,\"purpose\":\"Personal\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerCannotApproveLoanReturns403() throws Exception {
        mockMvc.perform(patch("/api/loans/1/decision?status=APPROVED"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@finserve.com", roles = "ADMIN")
    void adminApproveLoanReturnsApproved() throws Exception {
        var approved = new LoanResponse(1L, 1L, new BigDecimal("150000.00"), new BigDecimal("12.00"), 24, "Personal", LoanStatus.APPROVED, "admin@finserve.com", LocalDateTime.now(), LocalDateTime.now());
        when(service.decide(1L, "APPROVED", "admin@finserve.com")).thenReturn(approved);

        mockMvc.perform(patch("/api/loans/1/decision?status=APPROVED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.reviewedBy").value("admin@finserve.com"));
    }
}
