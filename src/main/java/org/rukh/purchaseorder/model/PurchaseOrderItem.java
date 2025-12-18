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
@Table(name = "purchase_order_items")
public class PurchaseOrderItem extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "po_item_id")
    public Long poItemId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "po_id", nullable = false)
    public PurchaseOrder purchaseOrder;
    
    @Column(name = "sku", nullable = false, length = 100)
    public String sku;
    
    @Column(length = 500)
    public String description;
    
    @Column(name = "ordered_quantity", nullable = false)
    public BigDecimal orderedQuantity;
    
    @Column(name = "unit_price", nullable = false, precision = 15, scale = 2)
    public BigDecimal unitPrice;
    
    @Column(precision = 5, scale = 2)
    public BigDecimal tax = BigDecimal.ZERO;
    
    @Column(name = "line_total", precision = 15, scale = 2)
    public BigDecimal lineTotal;
    
    @Column(name = "received_quantity", precision = 15, scale = 2)
    public BigDecimal receivedQuantity = BigDecimal.ZERO;
    
    @Column(name = "pending_quantity", precision = 15, scale = 2)
    public BigDecimal pendingQuantity;
    
    @PrePersist
    @PreUpdate
    public void calculateTotals() {
        lineTotal = orderedQuantity.multiply(unitPrice);
        if (tax != null && tax.compareTo(BigDecimal.ZERO) > 0) {
            lineTotal = lineTotal.add(lineTotal.multiply(tax.divide(BigDecimal.valueOf(100))));
        }
        pendingQuantity = orderedQuantity.subtract(receivedQuantity);
    }

}
