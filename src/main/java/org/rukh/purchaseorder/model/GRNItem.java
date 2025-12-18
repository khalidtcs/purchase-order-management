package org.rukh.purchaseorder.model;

import java.math.BigDecimal;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "grn_items")
public class GRNItem extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "grn_item_id")
    public Long grnItemId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grn_id", nullable = false)
    public GoodsReceiptNote grn;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "po_item_id", nullable = false)
    public PurchaseOrderItem poItem;
    
    @Column(name = "received_quantity", nullable = false, precision = 15, scale = 2)
    public BigDecimal receivedQuantity;
    
    @Column(name = "damaged_quantity", precision = 15, scale = 2)
    public BigDecimal damagedQuantity = BigDecimal.ZERO;
    
    @Column(name = "rejected_quantity", precision = 15, scale = 2)
    public BigDecimal rejectedQuantity = BigDecimal.ZERO;
    
    @Column(name = "accepted_quantity", precision = 15, scale = 2)
    public BigDecimal acceptedQuantity;
    
    @Column(length = 500)
    public String remarks;
    
    @PrePersist
    @PreUpdate
    public void calculateAccepted() {
        acceptedQuantity = receivedQuantity
            .subtract(damagedQuantity)
            .subtract(rejectedQuantity);
    }

}
