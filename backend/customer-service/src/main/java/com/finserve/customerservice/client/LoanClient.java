package com.finserve.customerservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

@FeignClient(name = "loan-service")
public interface LoanClient {
    @GetMapping("/api/loans/customer/{customerId}")
    List<Map<String, Object>> getLoansByCustomerId(@PathVariable("customerId") Long customerId);
}
