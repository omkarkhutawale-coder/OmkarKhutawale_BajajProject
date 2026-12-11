package com.finserve.loanservice.service;

import com.finserve.loanservice.client.CustomerClient;
import com.finserve.loanservice.dto.LoanDto.LoanRequest;
import com.finserve.loanservice.dto.LoanDto.LoanResponse;
import com.finserve.loanservice.entity.Loan;
import com.finserve.loanservice.entity.LoanStatus;
import com.finserve.loanservice.repository.LoanRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoanService {
    private final LoanRepository repo;
    private final CustomerClient customerClient;

    public LoanService(LoanRepository repo, CustomerClient customerClient) {
        this.repo = repo;
        this.customerClient = customerClient;
    }

    public List<LoanResponse> findAll() {
        return repo.findAll().stream().map(LoanResponse::from).toList();
    }

    public LoanResponse findById(Long id) {
        return LoanResponse.from(getEntityById(id));
    }

    public List<LoanResponse> findByCustomerId(Long customerId) {
        return repo.findByCustomerId(customerId).stream().map(LoanResponse::from).toList();
    }

    @Transactional
    public LoanResponse create(Long targetCustomerId, LoanRequest req) {
        verifyCustomerExists(targetCustomerId);

        Loan loan = new Loan();
        loan.setCustomerId(targetCustomerId);
        loan.setPrincipalAmount(req.principalAmount());
        loan.setAnnualInterestRate(req.annualInterestRate());
        loan.setTenureMonths(req.tenureMonths());
        loan.setPurpose(req.purpose());
        loan.setStatus(LoanStatus.PENDING);
        return LoanResponse.from(repo.save(loan));
    }

    @Transactional
    public LoanResponse decide(Long id, String statusValue, String reviewerEmail) {
        LoanStatus nextStatus;
        try {
            nextStatus = LoanStatus.valueOf(statusValue.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status must be APPROVED or REJECTED");
        }
        if (nextStatus != LoanStatus.APPROVED && nextStatus != LoanStatus.REJECTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status must be APPROVED or REJECTED");
        }

        Loan loan = getEntityById(id);
        loan.setStatus(nextStatus);
        loan.setReviewedBy(reviewerEmail);
        loan.setReviewedAt(LocalDateTime.now());
        return LoanResponse.from(repo.save(loan));
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan not found: " + id);
        }
        repo.deleteById(id);
    }

    private Loan getEntityById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan not found: " + id));
    }

    private void verifyCustomerExists(Long customerId) {
        try {
            customerClient.getCustomerById(customerId);
        } catch (FeignException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + customerId);
        } catch (FeignException.Forbidden ex) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized for customer ID: " + customerId);
        } catch (FeignException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Customer service is currently unavailable");
        }
    }
}
