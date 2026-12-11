package com.finserve.emiservice.client;

import com.finserve.emiservice.dto.EmiDto.LoanSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "loan-service")
public interface LoanClient {
    @GetMapping("/api/loans/{id}")
    LoanSummary getLoanById(@PathVariable("id") Long id);
}
