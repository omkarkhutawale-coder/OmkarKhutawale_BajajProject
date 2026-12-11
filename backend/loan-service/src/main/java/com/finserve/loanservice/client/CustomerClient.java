package com.finserve.loanservice.client;

import com.finserve.loanservice.dto.LoanDto.CustomerSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service")
public interface CustomerClient {
    @GetMapping("/api/customers/{id}")
    CustomerSummary getCustomerById(@PathVariable("id") Long id);
}
