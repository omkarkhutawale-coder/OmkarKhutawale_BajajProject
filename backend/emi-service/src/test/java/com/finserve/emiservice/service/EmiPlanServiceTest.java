package com.finserve.emiservice.service;

import com.finserve.emiservice.client.LoanClient;
import com.finserve.emiservice.dto.EmiDto.EmiPlanRequest;
import com.finserve.emiservice.dto.EmiDto.EmiPlanResponse;
import com.finserve.emiservice.dto.EmiDto.LoanSummary;
import com.finserve.emiservice.entity.EmiPlan;
import com.finserve.emiservice.entity.InstallmentStatus;
import com.finserve.emiservice.repository.EmiPlanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmiPlanServiceTest {

    @Mock
    private EmiPlanRepository repo;

    @Mock
    private LoanClient loanClient;

    @InjectMocks
    private EmiPlanService service;

    @Test
    void createGeneratesBigDecimalScheduleForApprovedLoanAndPayMarksFirstPaid() {
        var req = new EmiPlanRequest(1L, new BigDecimal("120000"), new BigDecimal("12"), 12);
        var approvedLoan = new LoanSummary(1L, 1L, new BigDecimal("120000"), new BigDecimal("12"), 12, "APPROVED");

        when(repo.findByLoanId(1L)).thenReturn(Optional.empty());
        when(loanClient.getLoanById(1L)).thenReturn(approvedLoan);

        final EmiPlan[] holder = new EmiPlan[1];
        when(repo.save(any(EmiPlan.class))).thenAnswer(inv -> {
            EmiPlan p = inv.getArgument(0);
            if (p.getId() == null) p.setId(10L);
            holder[0] = p;
            return p;
        });

        EmiPlanResponse created = service.create(req);
        assertEquals(12, created.installments().size());
        assertEquals(new BigDecimal("10661.85"), created.monthlyEmi());
        assertEquals(InstallmentStatus.DUE, created.installments().get(0).status());

        when(repo.findById(10L)).thenReturn(Optional.of(holder[0]));
        EmiPlanResponse afterPay = service.pay(10L, 1L, false);
        assertEquals(InstallmentStatus.PAID, afterPay.installments().get(0).status());
        assertEquals(InstallmentStatus.DUE, afterPay.installments().get(1).status());
    }

    @Test
    void unapprovedLoanThrowsConflict() {
        var req = new EmiPlanRequest(2L, new BigDecimal("100000"), new BigDecimal("10"), 12);
        var pendingLoan = new LoanSummary(2L, 1L, new BigDecimal("100000"), new BigDecimal("10"), 12, "PENDING");

        when(repo.findByLoanId(2L)).thenReturn(Optional.empty());
        when(loanClient.getLoanById(2L)).thenReturn(pendingLoan);

        assertThrows(ResponseStatusException.class, () -> service.create(req));
    }

    @Test
    void duplicateLoanPlanThrowsConflict() {
        var req = new EmiPlanRequest(1L, new BigDecimal("100000"), new BigDecimal("10"), 12);
        when(repo.findByLoanId(1L)).thenReturn(Optional.of(new EmiPlan()));
        assertThrows(ResponseStatusException.class, () -> service.create(req));
    }
}
