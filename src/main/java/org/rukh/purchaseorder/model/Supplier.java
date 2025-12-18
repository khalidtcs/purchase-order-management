package org.rukh.purchaseorder.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "suppliers")
public class Supplier extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "supplier_id")
    public Long supplierId;
    
    @Column(nullable = false, length = 200)
    public String name;
    
    @Column(name = "contact_details", length = 500)
    public String contactDetails;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_terms", nullable = false)
    public PaymentTerms paymentTerms;
    
    @Column(name = "lead_time_days")
    public Integer leadTimeDays;
    
    @Column(name = "rating", precision = 3, scale = 2)
    public BigDecimal rating;
    
    @Column(name = "gst_tax_id", length = 50)
    public String gstTaxId;
    
    @Column(name = "is_active")
    public Boolean isActive = true;
    
    @Column(name = "created_at")
    public LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    public LocalDateTime updatedAt = LocalDateTime.now();
    
    public enum PaymentTerms {
        ADVANCE, NET_15, NET_30, NET_25, NET_50
    }
}
