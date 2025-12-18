package org.rukh.purchaseorder.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.PrePersist;

@Entity
@Table(name = "purchase_orders")
public class PurchaseOrder extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "po_id")
    public Long poId;
    
    @Column(name = "po_number", unique = true, nullable = false, length = 50)
    public String poNumber;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    public Supplier supplier;
    
    @Column(name = "po_date", nullable = false)
    public LocalDate poDate;
    
    @Column(name = "expected_delivery_date")
    public LocalDate expectedDeliveryDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public POStatus status = POStatus.DRAFT;
    
    @Column(name = "total_amount", precision = 15, scale = 2)
    public BigDecimal totalAmount = BigDecimal.ZERO;
    
    @Column(name = "created_by", length = 100)
    public String createdBy;
    
    @Column(name = "approved_by", length = 100)
    public String approvedBy;
    
    @Column(name = "approved_at")
    public LocalDateTime approvedAt;
    
    @Column(name = "sent_at")
    public LocalDateTime sentAt;
    
    @Column(name = "sent_mode", length = 50)
    public String sentMode;
    
    @Column(name = "notes", length = 1000)
    public String notes;
    
    @Column(name = "created_at")
    public LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    public LocalDateTime updatedAt = LocalDateTime.now();
    
    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<PurchaseOrderItem> items = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (this.poNumber == null) {
            // This will be set by the service layer now
            this.poNumber = "TEMP-" + System.currentTimeMillis();
        }
    }
    
    public enum POStatus {
        DRAFT, APPROVED, SENT, PARTIALLY_RECEIVED, RECEIVED, CLOSED, CANCELLED
    }

}
