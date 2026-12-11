package com.finserve.emiservice.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "emi_plan")
public class EmiPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long loanId;

    private Long customerId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal principalAmount;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal annualInterestRate;

    @Column(nullable = false)
    private Integer tenureMonths;

    @Column(precision = 15, scale = 2)
    private BigDecimal monthlyEmi;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("installmentNumber ASC")
    private List<Installment> installments = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long v) { id = v; }

    public Long getLoanId() { return loanId; }
    public void setLoanId(Long v) { loanId = v; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public BigDecimal getPrincipalAmount() { return principalAmount; }
    public void setPrincipalAmount(BigDecimal v) { principalAmount = v; }

    public BigDecimal getAnnualInterestRate() { return annualInterestRate; }
    public void setAnnualInterestRate(BigDecimal v) { annualInterestRate = v; }

    public Integer getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(Integer v) { tenureMonths = v; }

    public BigDecimal getMonthlyEmi() { return monthlyEmi; }
    public void setMonthlyEmi(BigDecimal v) { monthlyEmi = v; }

    public List<Installment> getInstallments() { return installments; }
    public void setInstallments(List<Installment> v) { installments = v; }
}
