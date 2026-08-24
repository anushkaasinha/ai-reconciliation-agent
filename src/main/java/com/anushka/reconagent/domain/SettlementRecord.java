package com.anushka.reconagent.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "settlement_records")
public class SettlementRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "settlement_id", nullable = false)
    private String settlementId;

    @Column(name = "utr")
    private String utr;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type")
    private TransactionType transactionType;

    @Column(name = "gross_amount", precision = 19, scale = 4)
    private BigDecimal grossAmount;

    @Column(name = "razorpay_fee", precision = 19, scale = 4)
    private BigDecimal razorpayFee;

    @Column(name = "tax", precision = 19, scale = 4)
    private BigDecimal tax;

    @Column(name = "settled_amount", precision = 19, scale = 4)
    private BigDecimal settledAmount;

    @Column(name = "settlement_date")
    private LocalDate settlementDate;

    public SettlementRecord() {}

    public SettlementRecord(String settlementId, String utr, TransactionType transactionType,
                            BigDecimal grossAmount, BigDecimal razorpayFee, BigDecimal tax,
                            BigDecimal settledAmount, LocalDate settlementDate) {
        this.settlementId = settlementId;
        this.utr = utr;
        this.transactionType = transactionType;
        this.grossAmount = grossAmount;
        this.razorpayFee = razorpayFee;
        this.tax = tax;
        this.settledAmount = settledAmount;
        this.settlementDate = settlementDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSettlementId() { return settlementId; }
    public void setSettlementId(String settlementId) { this.settlementId = settlementId; }

    public String getUtr() { return utr; }
    public void setUtr(String utr) { this.utr = utr; }

    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }

    public BigDecimal getGrossAmount() { return grossAmount; }
    public void setGrossAmount(BigDecimal grossAmount) { this.grossAmount = grossAmount; }

    public BigDecimal getRazorpayFee() { return razorpayFee; }
    public void setRazorpayFee(BigDecimal razorpayFee) { this.razorpayFee = razorpayFee; }

    public BigDecimal getTax() { return tax; }
    public void setTax(BigDecimal tax) { this.tax = tax; }

    public BigDecimal getSettledAmount() { return settledAmount; }
    public void setSettledAmount(BigDecimal settledAmount) { this.settledAmount = settledAmount; }

    public LocalDate getSettlementDate() { return settlementDate; }
    public void setSettlementDate(LocalDate settlementDate) { this.settlementDate = settlementDate; }
}
