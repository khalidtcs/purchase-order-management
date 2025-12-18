package org.rukh.purchaseorder.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.rukh.purchaseorder.model.PurchaseOrder;

public class PurchaseOrderDTO {

    public Long poId;
    public String poNumber;
    public Long supplierId;
    public String supplierName;
    public LocalDate poDate;
    public LocalDate expectedDeliveryDate;
    public PurchaseOrder.POStatus status;
    public BigDecimal totalAmount;
    public String createdBy;
    public String approvedBy;
    public LocalDateTime approvedAt;
    public String notes;
    public List<POItemDTO> items;

}