package com.finserve.emiservice.service;

import com.finserve.emiservice.client.LoanClient;
import com.finserve.emiservice.dto.EmiDto.EmiPlanRequest;
import com.finserve.emiservice.dto.EmiDto.EmiPlanResponse;
import com.finserve.emiservice.dto.EmiDto.LoanSummary;
import com.finserve.emiservice.entity.EmiPlan;
import com.finserve.emiservice.entity.Installment;
import com.finserve.emiservice.entity.InstallmentStatus;
import com.finserve.emiservice.repository.EmiPlanRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmiPlanService {
    private final EmiPlanRepository repo;
    private final LoanClient loanClient;

    public EmiPlanService(EmiPlanRepository repo, LoanClient loanClient) {
        this.repo = repo;
        this.loanClient = loanClient;
    }

    public List<EmiPlanResponse> all() {
        return repo.findAll().stream().map(EmiPlanResponse::from).toList();
    }

    public List<EmiPlanResponse> byCustomer(Long customerId) {
        return repo.findByCustomerId(customerId).stream().map(EmiPlanResponse::from).toList();
    }

    @Transactional
    public EmiPlanResponse create(EmiPlanRequest req) {
        if (repo.findByLoanId(req.loanId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "EMI plan already exists for loan: " + req.loanId());
        }

        LoanSummary loan = verifyApprovedLoan(req.loanId());

        EmiPlan plan = new EmiPlan();
        plan.setLoanId(req.loanId());
        plan.setCustomerId(loan.customerId());
        plan.setPrincipalAmount(req.principalAmount().setScale(2, RoundingMode.HALF_UP));
        plan.setAnnualInterestRate(req.annualInterestRate().setScale(2, RoundingMode.HALF_UP));
        plan.setTenureMonths(req.tenureMonths());

        BigDecimal monthlyEmi = computeMonthlyEmi(
                req.principalAmount(),
                req.annualInterestRate(),
                req.tenureMonths()
        );
        plan.setMonthlyEmi(monthlyEmi);

        for (int i = 1; i <= req.tenureMonths(); i++) {
            Installment inst = new Installment();
            inst.setInstallmentNumber(i);
            inst.setAmount(monthlyEmi);
            inst.setDueDate(LocalDate.now().plusMonths(i));
            inst.setStatus(InstallmentStatus.DUE);
            inst.setPlan(plan);
            plan.getInstallments().add(inst);
        }

        return EmiPlanResponse.from(repo.save(plan));
    }

    public EmiPlanResponse find(Long id) {
        EmiPlan plan = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "EMI plan not found: " + id));
        return EmiPlanResponse.from(plan);
    }

    public EmiPlanResponse byLoan(Long loanId) {
        EmiPlan plan = repo.findByLoanId(loanId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "EMI plan not found for loan: " + loanId));
        return EmiPlanResponse.from(plan);
    }

    @Transactional
    public EmiPlanResponse pay(Long id, Long requesterCustomerId, boolean isAdmin) {
        EmiPlan plan = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "EMI plan not found: " + id));

        if (!isAdmin && (plan.getCustomerId() == null || !plan.getCustomerId().equals(requesterCustomerId))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied to this EMI plan");
        }

        Installment next = plan.getInstallments().stream()
                .filter(x -> x.getStatus() == InstallmentStatus.DUE)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "No unpaid installments"));
        next.setStatus(InstallmentStatus.PAID);
        next.setPaidAt(LocalDateTime.now());
        return EmiPlanResponse.from(repo.save(plan));
    }

    public BigDecimal computeMonthlyEmi(BigDecimal principal, BigDecimal annualRate, int tenureMonths) {
        if (annualRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(tenureMonths), 2, RoundingMode.HALF_UP);
        }
        MathContext mc = MathContext.DECIMAL128;
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(1200), mc);
        BigDecimal onePlusRPowerN = BigDecimal.ONE.add(monthlyRate, mc).pow(tenureMonths, mc);
        BigDecimal numerator = principal.multiply(monthlyRate, mc).multiply(onePlusRPowerN, mc);
        BigDecimal denominator = onePlusRPowerN.subtract(BigDecimal.ONE, mc);
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    private LoanSummary verifyApprovedLoan(Long loanId) {
        LoanSummary loan;
        try {
            loan = loanClient.getLoanById(loanId);
        } catch (FeignException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan not found: " + loanId);
        } catch (FeignException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Loan service is currently unavailable");
        }
        if (!"APPROVED".equalsIgnoreCase(loan.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "EMI plan can only be created for an APPROVED loan");
        }
        return loan;
    }
}
