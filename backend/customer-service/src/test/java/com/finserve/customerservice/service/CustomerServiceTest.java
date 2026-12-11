package com.finserve.customerservice.service;

import com.finserve.customerservice.client.LoanClient;
import com.finserve.customerservice.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository repo;

    @Mock
    private LoanClient loanClient;

    @InjectMocks
    private CustomerService service;

    @Test
    void deleteBlockedWhenCustomerHasLoans() {
        when(repo.existsById(1L)).thenReturn(true);
        when(loanClient.getLoansByCustomerId(1L)).thenReturn(List.of(Map.of("id", 10L)));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.delete(1L));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(repo, never()).deleteById(1L);
    }

    @Test
    void deleteSucceedsWhenCustomerHasNoLoans() {
        when(repo.existsById(2L)).thenReturn(true);
        when(loanClient.getLoansByCustomerId(2L)).thenReturn(List.of());

        service.delete(2L);
        verify(repo).deleteById(2L);
    }
}
