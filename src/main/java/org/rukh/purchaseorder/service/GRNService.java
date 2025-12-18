package org.rukh.purchaseorder.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.rukh.purchaseorder.dto.CreateGRNRequest;
import org.rukh.purchaseorder.dto.GRNItemDTO;
import org.rukh.purchaseorder.dto.GRNItemRequest;
import org.rukh.purchaseorder.dto.GoodsReceiptNoteDTO;
import org.rukh.purchaseorder.model.GRNItem;
import org.rukh.purchaseorder.model.GoodsReceiptNote;
import org.rukh.purchaseorder.model.PurchaseOrder;
import org.rukh.purchaseorder.model.PurchaseOrderItem;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.rukh.purchaseorder.util.SequenceGenerator;

@ApplicationScoped
public class GRNService {

    @Inject
    PurchaseOrderService poService;

    @Inject
    SequenceGenerator sequenceGenerator;
    
    @Transactional
    public GoodsReceiptNoteDTO createGRN(CreateGRNRequest request) {
        PurchaseOrder po = PurchaseOrder.findById(request.poId);
        if (po == null) {
            throw new NotFoundException("Purchase Order not found");
        }
        
        if (po.status != PurchaseOrder.POStatus.SENT && 
            po.status != PurchaseOrder.POStatus.PARTIALLY_RECEIVED) {
            throw new BadRequestException("PO must be SENT or PARTIALLY_RECEIVED to create GRN");
        }
        
        // Create GRN
        GoodsReceiptNote grn = new GoodsReceiptNote();
        grn.purchaseOrder = po;
        grn.receivedDate = request.receivedDate;
        grn.receivedBy = request.receivedBy;
        grn.qualityCheckStatus = GoodsReceiptNote.QualityStatus.PENDING;

        // Generate GRN Number BEFORE persisting
        grn.grnNumber = sequenceGenerator.generateGRNNumberWithYearReset();
        
        boolean allItemsFullyReceived = true;
        boolean anyItemReceived = false;
        
        // Process items
        for (GRNItemRequest itemReq : request.items) {
            PurchaseOrderItem poItem = PurchaseOrderItem.findById(itemReq.poItemId);
            if (poItem == null || !poItem.purchaseOrder.poId.equals(request.poId)) {
                throw new BadRequestException("Invalid PO Item ID");
            }
            
            // Create GRN item
            GRNItem grnItem = new GRNItem();
            grnItem.grn = grn;
            grnItem.poItem = poItem;
            grnItem.receivedQuantity = itemReq.receivedQuantity;
            grnItem.damagedQuantity = itemReq.damagedQuantity;
            grnItem.rejectedQuantity = itemReq.rejectedQuantity;
            grnItem.remarks = itemReq.remarks;
            grnItem.calculateAccepted();
            
            grn.items.add(grnItem);
            
            // Update PO item
            poItem.receivedQuantity = poItem.receivedQuantity.add(grnItem.acceptedQuantity);
            poItem.pendingQuantity = poItem.orderedQuantity.subtract(poItem.receivedQuantity);
            
            if (poItem.pendingQuantity.compareTo(BigDecimal.ZERO) > 0) {
                allItemsFullyReceived = false;
            }
            if (grnItem.acceptedQuantity.compareTo(BigDecimal.ZERO) > 0) {
                anyItemReceived = true;
            }
        }
        
        grn.persist();
        
        // Generate GRN Number
        grn.grnNumber = generateGRNNumber(grn.grnId);
        
        // Update PO status
        if (allItemsFullyReceived && anyItemReceived) {
            po.status = PurchaseOrder.POStatus.RECEIVED;
        } else if (anyItemReceived) {
            po.status = PurchaseOrder.POStatus.PARTIALLY_RECEIVED;
        }
        
        return convertToDTO(grn);
    }
    
    @Transactional
    public GoodsReceiptNoteDTO updateQualityStatus(Long grnId, 
                                                   GoodsReceiptNote.QualityStatus status) {
        GoodsReceiptNote grn = GoodsReceiptNote.findById(grnId);
        if (grn == null) {
            throw new NotFoundException("GRN not found");
        }
        
        grn.qualityCheckStatus = status;
        return convertToDTO(grn);
    }
    
    public GoodsReceiptNoteDTO getGRN(Long grnId) {
        GoodsReceiptNote grn = GoodsReceiptNote.findById(grnId);
        if (grn == null) {
            throw new NotFoundException("GRN not found");
        }
        return convertToDTO(grn);
    }
    
    public List<GoodsReceiptNoteDTO> getGRNsForPO(Long poId) {
        return GoodsReceiptNote.<GoodsReceiptNote>find("purchaseOrder.poId", poId)
            .list().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    private String generateGRNNumber(Long grnId) {
        String year = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));
        return String.format("GRN-%s-%05d", year, grnId);
    }
    
    private GoodsReceiptNoteDTO convertToDTO(GoodsReceiptNote grn) {
        GoodsReceiptNoteDTO dto = new GoodsReceiptNoteDTO();
        dto.grnId = grn.grnId;
        dto.grnNumber = grn.grnNumber;
        dto.poId = grn.purchaseOrder.poId;
        dto.poNumber = grn.purchaseOrder.poNumber;
        dto.receivedDate = grn.receivedDate;
        dto.receivedBy = grn.receivedBy;
        dto.qualityCheckStatus = grn.qualityCheckStatus;
        
        dto.items = grn.items.stream().map(item -> {
            GRNItemDTO itemDTO = new GRNItemDTO();
            itemDTO.grnItemId = item.grnItemId;
            itemDTO.poItemId = item.poItem.poItemId;
            itemDTO.sku = item.poItem.sku;
            itemDTO.description = item.poItem.description;
            itemDTO.orderedQuantity = item.poItem.orderedQuantity;
            itemDTO.receivedQuantity = item.receivedQuantity;
            itemDTO.damagedQuantity = item.damagedQuantity;
            itemDTO.rejectedQuantity = item.rejectedQuantity;
            itemDTO.acceptedQuantity = item.acceptedQuantity;
            itemDTO.remarks = item.remarks;
            return itemDTO;
        }).collect(Collectors.toList());
        
        return dto;
    }

}
