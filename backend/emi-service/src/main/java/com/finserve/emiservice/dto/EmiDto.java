package com.finserve.emiservice.dto;

import com.finserve.emiservice.entity.EmiPlan;
import com.finserve.emiservice.entity.Installment;
import com.finserve.emiservice.entity.InstallmentStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class EmiDto {
    private EmiDto() {}

    public record EmiPlanRequest(
            @NotNull(message = "Loan ID is required")
            @Positive(message = "Loan ID must be positive")
            Long loanId,

            @NotNull(message = "Principal amount is required")
            @DecimalMin(value = "1.00", message = "Principal amount must be greater than 0")
            BigDecimal principalAmount,

            @NotNull(message = "Annual interest rate is required")
            @DecimalMin(value = "0.0", message = "Annual interest rate cannot be negative")
            BigDecimal annualInterestRate,

            @NotNull(message = "Tenure is required")
            @Min(value = 1, message = "Tenure must be at least 1 month")
            @Max(value = 360, message = "Tenure cannot exceed 360 months")
            Integer tenureMonths
    ) {}

    public record InstallmentResponse(
            Long id,
            Integer installmentNumber,
            BigDecimal amount,
            LocalDate dueDate,
            InstallmentStatus status,
            LocalDateTime paidAt
    ) {
        public static InstallmentResponse from(Installment i) {
            return new InstallmentResponse(i.getId(), i.getInstallmentNumber(), i.getAmount(), i.getDueDate(), i.getStatus(), i.getPaidAt());
        }
    }

    public record EmiPlanResponse(
            Long id,
            Long loanId,
            Long customerId,
            BigDecimal principalAmount,
            BigDecimal annualInterestRate,
            Integer tenureMonths,
            BigDecimal monthlyEmi,
            List<InstallmentResponse> installments
    ) {
        public static EmiPlanResponse from(EmiPlan p) {
            return new EmiPlanResponse(
                    p.getId(),
                    p.getLoanId(),
                    p.getCustomerId(),
                    p.getPrincipalAmount(),
                    p.getAnnualInterestRate(),
                    p.getTenureMonths(),
                    p.getMonthlyEmi(),
                    p.getInstallments().stream().map(InstallmentResponse::from).toList()
            );
        }
    }

    public record LoanSummary(
            Long id,
            Long customerId,
            BigDecimal principalAmount,
            BigDecimal annualInterestRate,
            Integer tenureMonths,
            String status
    ) {}
}
