package com.finserve.emiservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "installment")
public class Installment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer installmentNumber;

    @Column(precision = 15, scale = 2)
    private BigDecimal amount;

    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private InstallmentStatus status = InstallmentStatus.DUE;

    private LocalDateTime paidAt;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private EmiPlan plan;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getInstallmentNumber() { return installmentNumber; }
    public void setInstallmentNumber(Integer v) { installmentNumber = v; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal v) { amount = v; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate v) { dueDate = v; }

    public InstallmentStatus getStatus() { return status; }
    public void setStatus(InstallmentStatus v) { status = v; }

    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }

    public EmiPlan getPlan() { return plan; }
    public void setPlan(EmiPlan v) { plan = v; }
}
