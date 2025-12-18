package org.rukh.purchaseorder.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "invoices")
public class Invoice extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "invoice_id")
    public Long invoiceId;
    
    @Column(name = "supplier_invoice_no", nullable = false, length = 100)
    public String supplierInvoiceNo;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "po_id", nullable = false)
    public PurchaseOrder purchaseOrder;
    
    @Column(name = "invoice_date", nullable = false)
    public LocalDate invoiceDate;
    
    @Column(name = "invoice_amount", nullable = false, precision = 15, scale = 2)
    public BigDecimal invoiceAmount;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    public PaymentStatus paymentStatus = PaymentStatus.PENDING;
    
    @Column(name = "payment_date")
    public LocalDate paymentDate;
    
    @Column(name = "created_at")
    public LocalDateTime createdAt = LocalDateTime.now();
    
    public enum PaymentStatus {
        PENDING, PARTIALLY_PAID, PAID, OVERDUE
    }

}
