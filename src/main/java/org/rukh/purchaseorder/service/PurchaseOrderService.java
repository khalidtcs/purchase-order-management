package org.rukh.purchaseorder.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.BadRequestException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.rukh.purchaseorder.dto.ApprovalRequest;
import org.rukh.purchaseorder.dto.CreatePORequest;
import org.rukh.purchaseorder.dto.POItemDTO;
import org.rukh.purchaseorder.dto.POItemRequest;
import org.rukh.purchaseorder.dto.PurchaseOrderDTO;
import org.rukh.purchaseorder.dto.SendPORequest;
import org.rukh.purchaseorder.model.PurchaseOrder;
import org.rukh.purchaseorder.model.PurchaseOrderItem;
import org.rukh.purchaseorder.model.Supplier;
import org.rukh.purchaseorder.util.SequenceGenerator;

@ApplicationScoped
public class PurchaseOrderService {

    @Inject
    SequenceGenerator sequenceGenerator;
    
    private static final BigDecimal AUTO_APPROVE_THRESHOLD = new BigDecimal("50000");
    
    @Transactional
    public PurchaseOrderDTO createPurchaseOrder(CreatePORequest request) {
        // Validate supplier
        Supplier supplier = Supplier.findById(request.supplierId);
        if (supplier == null || !supplier.isActive) {
            throw new BadRequestException("Invalid or inactive supplier");
        }
        
        // Create PO
        PurchaseOrder po = new PurchaseOrder();
                
        po.supplier = supplier;
        po.poDate = LocalDate.now();
        po.expectedDeliveryDate = request.expectedDeliveryDate;
        po.createdBy = request.createdBy;
        po.notes = request.notes;
        po.status = PurchaseOrder.POStatus.DRAFT;
        
        // Add items and calculate total
        BigDecimal total = BigDecimal.ZERO;
        for (POItemRequest itemReq : request.items) {
            PurchaseOrderItem item = new PurchaseOrderItem();
            item.purchaseOrder = po;
            item.sku = itemReq.sku;
            item.description = itemReq.description;
            item.orderedQuantity = itemReq.orderedQuantity;
            item.unitPrice = itemReq.unitPrice;
            item.tax = itemReq.tax;
            item.calculateTotals();
            
            po.items.add(item);
            total = total.add(item.lineTotal);
        }
        
        po.totalAmount = total;
        
        
        // Generate PO Number after persist (to get ID)
//        po.poNumber = generatePONumber(po.poId);
        // Generate PO Number BEFORE persisting
        po.poNumber = sequenceGenerator.generatePONumberWithYearReset();

        po.persist();
        
        return convertToDTO(po);
    }
    
    @Transactional
    public PurchaseOrderDTO approvePurchaseOrder(Long poId, ApprovalRequest request) {
        PurchaseOrder po = PurchaseOrder.findById(poId);
        if (po == null) {
            throw new NotFoundException("Purchase Order not found");
        }
        
        if (po.status != PurchaseOrder.POStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT POs can be approved");
        }
        
        po.status = PurchaseOrder.POStatus.APPROVED;
        po.approvedBy = request.approvedBy;
        po.approvedAt = LocalDateTime.now();
        po.updatedAt = LocalDateTime.now();
        
        return convertToDTO(po);
    }
    
    @Transactional
    public PurchaseOrderDTO autoApproveIfEligible(Long poId) {
        PurchaseOrder po = PurchaseOrder.findById(poId);
        if (po == null) {
            throw new NotFoundException("Purchase Order not found");
        }
        
        if (po.totalAmount.compareTo(AUTO_APPROVE_THRESHOLD) < 0) {
            po.status = PurchaseOrder.POStatus.APPROVED;
            po.approvedBy = "SYSTEM_AUTO_APPROVED";
            po.approvedAt = LocalDateTime.now();
            po.updatedAt = LocalDateTime.now();
        }
        
        return convertToDTO(po);
    }
    
    @Transactional
    public PurchaseOrderDTO sendPurchaseOrder(Long poId, SendPORequest request) {
        PurchaseOrder po = PurchaseOrder.findById(poId);
        if (po == null) {
            throw new NotFoundException("Purchase Order not found");
        }
        
        if (po.status != PurchaseOrder.POStatus.APPROVED) {
            throw new BadRequestException("Only APPROVED POs can be sent");
        }
        
        // In real implementation, integrate with email/WhatsApp service
        po.status = PurchaseOrder.POStatus.SENT;
        po.sentAt = LocalDateTime.now();
        po.sentMode = request.mode;
        po.updatedAt = LocalDateTime.now();
        
        return convertToDTO(po);
    }
    
    @Transactional
    public PurchaseOrderDTO cancelPurchaseOrder(Long poId, String reason) {
        PurchaseOrder po = PurchaseOrder.findById(poId);
        if (po == null) {
            throw new NotFoundException("Purchase Order not found");
        }
        
        if (po.status == PurchaseOrder.POStatus.RECEIVED || 
            po.status == PurchaseOrder.POStatus.CLOSED) {
            throw new BadRequestException("Cannot cancel received or closed PO");
        }
        
        po.status = PurchaseOrder.POStatus.CANCELLED;
        po.notes = (po.notes != null ? po.notes + "\n" : "") + "CANCELLED: " + reason;
        po.updatedAt = LocalDateTime.now();
        
        return convertToDTO(po);
    }
    
    @Transactional
    public PurchaseOrderDTO closePurchaseOrder(Long poId) {
        PurchaseOrder po = PurchaseOrder.findById(poId);
        if (po == null) {
            throw new NotFoundException("Purchase Order not found");
        }
        
        // Check if all items are fully received or cancelled
        boolean allReceived = po.items.stream()
            .allMatch(item -> item.pendingQuantity.compareTo(BigDecimal.ZERO) == 0);
        
        if (!allReceived && po.status != PurchaseOrder.POStatus.RECEIVED) {
            throw new BadRequestException("Cannot close PO with pending items");
        }
        
        po.status = PurchaseOrder.POStatus.CLOSED;
        po.updatedAt = LocalDateTime.now();
        
        return convertToDTO(po);
    }
    
    public PurchaseOrderDTO getPurchaseOrder(Long poId) {
        PurchaseOrder po = PurchaseOrder.findById(poId);
        if (po == null) {
            throw new NotFoundException("Purchase Order not found");
        }
        return convertToDTO(po);
    }
    
    public List<PurchaseOrderDTO> getAllPurchaseOrders() {
        return PurchaseOrder.<PurchaseOrder>listAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public List<PurchaseOrderDTO> getPurchaseOrdersByStatus(PurchaseOrder.POStatus status) {
        return PurchaseOrder.<PurchaseOrder>find("status", status).list().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    private String generatePONumber(Long poId) {
        String year = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));
        return String.format("PO-%s-%05d", year, poId);
    }
    
    private PurchaseOrderDTO convertToDTO(PurchaseOrder po) {
        PurchaseOrderDTO dto = new PurchaseOrderDTO();
        dto.poId = po.poId;
        dto.poNumber = po.poNumber;
        dto.supplierId = po.supplier.supplierId;
        dto.supplierName = po.supplier.name;
        dto.poDate = po.poDate;
        dto.expectedDeliveryDate = po.expectedDeliveryDate;
        dto.status = po.status;
        dto.totalAmount = po.totalAmount;
        dto.createdBy = po.createdBy;
        dto.approvedBy = po.approvedBy;
        dto.approvedAt = po.approvedAt;
        dto.notes = po.notes;
        
        dto.items = po.items.stream().map(item -> {
            POItemDTO itemDTO = new POItemDTO();
            itemDTO.poItemId = item.poItemId;
            itemDTO.sku = item.sku;
            itemDTO.description = item.description;
            itemDTO.orderedQuantity = item.orderedQuantity;
            itemDTO.unitPrice = item.unitPrice;
            itemDTO.tax = item.tax;
            itemDTO.lineTotal = item.lineTotal;
            itemDTO.receivedQuantity = item.receivedQuantity;
            itemDTO.pendingQuantity = item.pendingQuantity;
            return itemDTO;
        }).collect(Collectors.toList());
        
        return dto;
    }

}

