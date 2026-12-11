package com.finserve.customerservice.service;

import com.finserve.customerservice.client.LoanClient;
import com.finserve.customerservice.dto.CustomerDto.CustomerRequest;
import com.finserve.customerservice.dto.CustomerDto.CustomerResponse;
import com.finserve.customerservice.entity.Customer;
import com.finserve.customerservice.repository.CustomerRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository repo;
    private final LoanClient loanClient;

    public CustomerService(CustomerRepository repo, LoanClient loanClient) {
        this.repo = repo;
        this.loanClient = loanClient;
    }

    public List<CustomerResponse> findAll() {
        return repo.findAll().stream().map(CustomerResponse::from).toList();
    }

    public CustomerResponse findById(Long id) {
        Customer c = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id));
        return CustomerResponse.from(c);
    }

    @Transactional
    public CustomerResponse create(CustomerRequest req) {
        Customer item = new Customer();
        item.setFullName(req.fullName());
        item.setEmail(req.email());
        item.setPhone(req.phone());
        item.setCity(req.city());
        return CustomerResponse.from(repo.save(item));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest req) {
        Customer existing = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id));
        existing.setFullName(req.fullName());
        existing.setEmail(req.email());
        existing.setPhone(req.phone());
        existing.setCity(req.city());
        return CustomerResponse.from(repo.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id);
        }
        try {
            var loans = loanClient.getLoansByCustomerId(id);
            if (loans != null && !loans.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cannot delete customer #" + id + " because they have " + loans.size() + " loan application(s)"
                );
            }
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (FeignException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to verify customer loan records; loan-service is unavailable"
            );
        }
        repo.deleteById(id);
    }
}
