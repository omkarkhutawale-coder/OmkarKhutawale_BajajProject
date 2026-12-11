package com.finserve.customerservice.controller;

import com.finserve.customerservice.dto.CustomerDto.CustomerRequest;
import com.finserve.customerservice.dto.CustomerDto.CustomerResponse;
import com.finserve.customerservice.exception.GlobalExceptionHandler;
import com.finserve.customerservice.security.JwtAuthenticationFilter;
import com.finserve.customerservice.security.SecurityConfig;
import com.finserve.customerservice.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, GlobalExceptionHandler.class})
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService service;

    @Test
    void unauthenticatedRequestReturns401() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerRoleCannotListAllCustomersReturns403() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createValidCustomerAsAdminReturns201() throws Exception {
        var saved = new CustomerResponse(1L, "Asha Patil", "asha@example.com", "9876543210", "Pune", LocalDateTime.now());
        when(service.create(any(CustomerRequest.class))).thenReturn(saved);

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Asha Patil\",\"email\":\"asha@example.com\",\"phone\":\"9876543210\",\"city\":\"Pune\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Asha Patil"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createInvalidEmailReturns400() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Asha Patil\",\"email\":\"not-an-email\",\"phone\":\"9876543210\",\"city\":\"Pune\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getMissingCustomerReturns404() throws Exception {
        when(service.findById(99L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: 99"));

        mockMvc.perform(get("/api/customers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Customer not found: 99"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void listAndUpdateCustomerAsAdminSucceed() throws Exception {
        var updated = new CustomerResponse(1L, "Asha K Patil", "asha@example.com", "9876543210", "Mumbai", LocalDateTime.now());
        when(service.findAll()).thenReturn(List.of(updated));
        when(service.update(eq(1L), any(CustomerRequest.class))).thenReturn(updated);

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].city").value("Mumbai"));

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Asha K Patil\",\"email\":\"asha@example.com\",\"phone\":\"9876543210\",\"city\":\"Mumbai\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Mumbai"));
    }
}
