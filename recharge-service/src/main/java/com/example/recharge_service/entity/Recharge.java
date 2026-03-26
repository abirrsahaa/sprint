package com.example.recharge_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "RECHARGE_RECORDS")
public class Recharge {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "recharge_seq_gen")
    @SequenceGenerator(name = "recharge_seq_gen", sequenceName = "recharge_seq", allocationSize = 1)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long operatorId;

    @Column(nullable = false)
    private Long planId;

    @Column(nullable = false)
    private String mobileNumber;

    @Column(nullable = false, precision = 10, scale = 2) // ✅ Better DB handling
    private BigDecimal amount;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false, updatable = false) // ✅ Prevent accidental update
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // ✅ Default constructor (REQUIRED for JPA)
    public Recharge() {}

    // ✅ Parameterized constructor
    public Recharge(Long userId, Long operatorId, Long planId,
                    String mobileNumber, BigDecimal amount, String status) {
        this.userId = userId;
        this.operatorId = operatorId;
        this.planId = planId;
        this.mobileNumber = mobileNumber;
        this.amount = amount;
        this.status = status;
    }

    // ✅ Auto set timestamps
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ✅ GETTERS

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public Long getPlanId() {
        return planId;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // ✅ SETTERS

    public void setId(Long id) {
        this.id = id;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}