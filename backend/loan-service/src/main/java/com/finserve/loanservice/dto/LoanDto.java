package com.finserve.loanservice.dto;

import com.finserve.loanservice.entity.Loan;
import com.finserve.loanservice.entity.LoanStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class LoanDto {
    private LoanDto() {}

    public record LoanRequest(
            @NotNull(message = "Customer ID is required")
            @Positive(message = "Customer ID must be positive")
            Long customerId,

            @NotNull(message = "Principal amount is required")
            @DecimalMin(value = "1.00", message = "Principal amount must be greater than 0")
            BigDecimal principalAmount,

            @NotNull(message = "Annual interest rate is required")
            @DecimalMin(value = "0.0", message = "Annual interest rate cannot be negative")
            BigDecimal annualInterestRate,

            @NotNull(message = "Tenure is required")
            @Min(value = 1, message = "Tenure must be at least 1 month")
            @Max(value = 360, message = "Tenure cannot exceed 360 months")
            Integer tenureMonths,

            @NotBlank(message = "Purpose is required")
            @Size(max = 200, message = "Purpose must be at most 200 characters")
            String purpose
    ) {}

    public record LoanResponse(
            Long id,
            Long customerId,
            BigDecimal principalAmount,
            BigDecimal annualInterestRate,
            Integer tenureMonths,
            String purpose,
            LoanStatus status,
            String reviewedBy,
            LocalDateTime reviewedAt,
            LocalDateTime createdAt
    ) {
        public static LoanResponse from(Loan l) {
            return new LoanResponse(
                    l.getId(),
                    l.getCustomerId(),
                    l.getPrincipalAmount(),
                    l.getAnnualInterestRate(),
                    l.getTenureMonths(),
                    l.getPurpose(),
                    l.getStatus(),
                    l.getReviewedBy(),
                    l.getReviewedAt(),
                    l.getCreatedAt()
            );
        }
    }

    public record CustomerSummary(Long id, String fullName, String email) {}
}
