package org.rukh.purchaseorder.model;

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
@Table(name = "goods_receipt_notes")
public class GoodsReceiptNote extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "grn_id")
    public Long grnId;
    
    @Column(name = "grn_number", unique = true, nullable = false, length = 50)
    public String grnNumber;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "po_id", nullable = false)
    public PurchaseOrder purchaseOrder;
    
    @Column(name = "received_date", nullable = false)
    public LocalDate receivedDate;
    
    @Column(name = "received_by", length = 100)
    public String receivedBy;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "quality_check_status")
    public QualityStatus qualityCheckStatus = QualityStatus.PENDING;
    
    @Column(name = "created_at")
    public LocalDateTime createdAt = LocalDateTime.now();
    
    @OneToMany(mappedBy = "grn", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<GRNItem> items = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (this.grnNumber == null) {
            this.grnNumber = "TEMP-" + System.currentTimeMillis();
        }
    }
    
    public enum QualityStatus {
        PENDING, PASS, FAIL, PARTIAL
    }

}
