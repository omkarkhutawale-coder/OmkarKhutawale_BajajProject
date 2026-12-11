package com.finserve.authservice.client;

import com.finserve.authservice.dto.AuthDtos.CustomerCreateRequest;
import com.finserve.authservice.dto.AuthDtos.CustomerCreatedResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "customer-service")
public interface CustomerClient {

    @PostMapping("/api/customers")
    CustomerCreatedResponse createCustomer(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestBody CustomerCreateRequest request
    );
}
