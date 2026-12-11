package com.finserve.emiservice.repository;

import com.finserve.emiservice.entity.EmiPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmiPlanRepository extends JpaRepository<EmiPlan, Long> {
    Optional<EmiPlan> findByLoanId(Long loanId);
    List<EmiPlan> findByCustomerId(Long customerId);
}
